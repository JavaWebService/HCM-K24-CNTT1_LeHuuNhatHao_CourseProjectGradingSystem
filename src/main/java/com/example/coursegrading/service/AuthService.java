package com.example.coursegrading.service;

import com.example.coursegrading.dto.*;
import com.example.coursegrading.exception.BadRequestException;
import com.example.coursegrading.exception.ConflictException;
import com.example.coursegrading.exception.ResourceNotFoundException;
import com.example.coursegrading.exception.UnauthorizedException;
import com.example.coursegrading.model.PasswordResetToken;
import com.example.coursegrading.model.RefreshToken;
import com.example.coursegrading.model.Role;
import com.example.coursegrading.model.User;
import com.example.coursegrading.repository.PasswordResetTokenRepository;
import com.example.coursegrading.repository.UserRepository;
import com.example.coursegrading.security.JwtService;
import com.example.coursegrading.security.TokenBlacklistService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final TokenBlacklistService tokenBlacklistService;
    private final long resetTokenMinutes;
    private final boolean exposeResetToken;

    public AuthService(UserRepository userRepository, PasswordResetTokenRepository passwordResetTokenRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService, RefreshTokenService refreshTokenService, TokenBlacklistService tokenBlacklistService, @Value("${app.password-reset.token-minutes}") long resetTokenMinutes, @Value("${app.password-reset.expose-token}") boolean exposeResetToken) {
        this.userRepository = userRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.tokenBlacklistService = tokenBlacklistService;
        this.resetTokenMinutes = resetTokenMinutes;
        this.exposeResetToken = exposeResetToken;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already exists");
        }
        User user = new User(request.username().trim(), passwordEncoder.encode(request.password()), request.fullName().trim(), request.email().trim().toLowerCase(), Role.STUDENT, true);
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!user.isActive()) {
            throw new UnauthorizedException("Account is inactive");
        }
        String accessToken = jwtService.generateAccessToken(user);
        RefreshToken refreshToken = refreshTokenService.create(user);
        return new AuthResponse(user.getFullName(), accessToken, refreshToken.getToken(), user.getRole());
    }

    @Transactional
    public TokenResponse refresh(RefreshRequest request) {
        RefreshToken rotatedToken = refreshTokenService.verifyAndRotate(request.refreshToken());
        String accessToken = jwtService.generateAccessToken(rotatedToken.getUser());
        return new TokenResponse(accessToken, rotatedToken.getToken());
    }

    @Transactional
    public void logout(String authorizationHeader, String username) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Bearer access token is required");
        }
        String accessToken = authorizationHeader.substring(7);
        try {
            tokenBlacklistService.blacklist(accessToken, jwtService.extractExpiration(accessToken).toInstant());
        } catch (Exception exception) {
            throw new UnauthorizedException("Access token is invalid or expired");
        }
        User user = userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        refreshTokenService.revokeAllForUser(user.getId());
    }

    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new BadRequestException("New password must be different from current password");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        refreshTokenService.revokeAllForUser(user.getId());
    }

    @Transactional
    public ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase()).orElse(null);
        if (user == null) {
            return new ForgotPasswordResponse(null);
        }
        passwordResetTokenRepository.deleteByUser_Id(user.getId());
        PasswordResetToken token = new PasswordResetToken();
        token.setToken(UUID.randomUUID().toString());
        token.setExpiryDate(LocalDateTime.now().plusMinutes(resetTokenMinutes));
        token.setUser(user);
        passwordResetTokenRepository.save(token);
        return new ForgotPasswordResponse(exposeResetToken ? token.getToken() : null);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.token())
                .orElseThrow(() -> new UnauthorizedException("Password reset token is invalid"));
        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            passwordResetTokenRepository.delete(resetToken);
            throw new UnauthorizedException("Password reset token has expired");
        }
        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        refreshTokenService.revokeAllForUser(user.getId());
        passwordResetTokenRepository.delete(resetToken);
    }
}
