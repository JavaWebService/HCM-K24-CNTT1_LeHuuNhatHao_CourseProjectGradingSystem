package com.example.coursegrading.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record RepositorySubmissionRequest(
        @NotNull(message = "Course id is required") Long courseId,
        @NotBlank(message = "Repository URL is required") @Pattern(regexp = "^https?://.+", message = "Repository URL must start with http:// or https://") String repositoryUrl
) {
}
