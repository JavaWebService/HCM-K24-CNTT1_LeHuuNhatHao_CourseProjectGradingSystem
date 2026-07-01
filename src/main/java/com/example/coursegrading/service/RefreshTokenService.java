package com.example.coursegrading.service;

import com.example.coursegrading.exception.UnauthorizedException;
import com.example.coursegrading.model.RefreshToken;
import com.example.coursegrading.model.User;
import com.example.coursegrading.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshTokenDays;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, @Value("${app.jwt.refresh-token-days}") long refreshTokenDays) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenDays = refreshTokenDays;
    }

    @Transactional
    public RefreshToken create(User user) {
        RefreshToken token = new RefreshToken();
        token.setToken(UUID.randomUUID().toString());
        token.setExpiryDate(LocalDateTime.now().plusDays(refreshTokenDays));
        token.setRevoked(false);
        token.setUser(user);
        return refreshTokenRepository.save(token);
    }

    @Transactional
    public RefreshToken verifyAndRotate(String rawToken) {
        RefreshToken token = refreshTokenRepository.findByToken(rawToken)
                .orElseThrow(() -> new UnauthorizedException("Refresh token is invalid"));
        if (token.isRevoked()) {
            throw new UnauthorizedException("Refresh token has been revoked");
        }
        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(token);
            throw new UnauthorizedException("Refresh token has expired");
        }
        token.setRevoked(true);
        refreshTokenRepository.save(token);
        return create(token.getUser());
    }

    @Transactional
    public void revokeAllForUser(Long userId) {
        refreshTokenRepository.deleteByUser_Id(userId);
    }
}
