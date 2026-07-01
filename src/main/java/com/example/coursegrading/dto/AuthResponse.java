package com.example.coursegrading.dto;

import com.example.coursegrading.model.Role;

public record AuthResponse(String fullName, String accessToken, String refreshToken, Role role) {
}
