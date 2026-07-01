package com.example.coursegrading.dto;

import com.example.coursegrading.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AdminUserUpdateRequest(
        @NotBlank(message = "Full name is required") @Size(max = 120, message = "Full name must not exceed 120 characters") String fullName,
        @NotBlank(message = "Email is required") @Email(message = "Email is invalid") String email,
        @NotNull(message = "Role is required") Role role,
        boolean active
) {
}
