package com.example.coursegrading.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GradeRequest(
        @NotNull(message = "Submission id is required") Long submissionId,
        @NotNull(message = "Score is required") @Min(value = 0, message = "Score cannot be less than 0") @Max(value = 100, message = "Score cannot exceed 100") Double score,
        @NotBlank(message = "Feedback is required") @Size(max = 2000, message = "Feedback must not exceed 2000 characters") String feedback
) {
}
