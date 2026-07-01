package com.example.coursegrading.dto;

import com.example.coursegrading.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AdminUserCreateRequest(
        @NotBlank(message = "Full name is required") @Size(max = 120, message = "Full name must not exceed 120 characters") String fullName,
        @NotBlank(message = "Username is required") @Pattern(regexp = "^[A-Za-z0-9_.-]{3,60}$", message = "Username must contain 3-60 valid characters") String username,
        @NotBlank(message = "Email is required") @Email(message = "Email is invalid") String email,
        @NotBlank(message = "Password is required") @Size(min = 6, max = 100, message = "Password must contain 6-100 characters") String password,
        @NotNull(message = "Role is required") Role role
) {
}
