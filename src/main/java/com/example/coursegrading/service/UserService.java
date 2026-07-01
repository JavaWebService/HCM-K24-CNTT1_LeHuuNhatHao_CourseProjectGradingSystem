package com.example.coursegrading.service;

import com.example.coursegrading.dto.AdminUserCreateRequest;
import com.example.coursegrading.dto.AdminUserUpdateRequest;
import com.example.coursegrading.dto.PageResponse;
import com.example.coursegrading.dto.UserResponse;
import com.example.coursegrading.exception.ConflictException;
import com.example.coursegrading.exception.ResourceNotFoundException;
import com.example.coursegrading.model.User;
import com.example.coursegrading.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAll(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = keyword == null || keyword.isBlank()
                ? userRepository.findAll(pageable)
                : userRepository.findByUsernameContainingIgnoreCaseOrFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword.trim(), keyword.trim(), keyword.trim(), pageable);
        return new PageResponse<>(users.getContent().stream().map(UserResponse::from).toList(), users.getNumber(), users.getSize(), users.getTotalElements(), users.getTotalPages(), users.isFirst(), users.isLast());
    }

    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return UserResponse.from(findUser(id));
    }

    @Transactional
    public UserResponse create(AdminUserCreateRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already exists");
        }
        User user = new User(request.username().trim(), passwordEncoder.encode(request.password()), request.fullName().trim(), request.email().trim().toLowerCase(), request.role(), true);
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse update(Long id, AdminUserUpdateRequest request) {
        User user = findUser(id);
        userRepository.findByEmail(request.email().trim().toLowerCase()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ConflictException("Email already exists");
            }
        });
        user.setFullName(request.fullName().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setRole(request.role());
        user.setActive(request.active());
        if (!request.active()) {
            refreshTokenService.revokeAllForUser(user.getId());
        }
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void deactivate(Long id) {
        User user = findUser(id);
        user.setActive(false);
        userRepository.save(user);
        refreshTokenService.revokeAllForUser(user.getId());
    }

    private User findUser(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}
