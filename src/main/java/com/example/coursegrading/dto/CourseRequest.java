package com.example.coursegrading.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record CourseRequest(
        @NotBlank(message = "Course code is required") @Size(max = 30, message = "Course code must not exceed 30 characters") String courseCode,
        @NotBlank(message = "Course name is required") @Size(max = 150, message = "Course name must not exceed 150 characters") String courseName,
        @Size(max = 2000, message = "Description must not exceed 2000 characters") String description,
        @NotNull(message = "Credits is required") @Positive(message = "Credits must be greater than 0") Integer credits,
        LocalDateTime submissionDeadline,
        boolean active
) {
}
