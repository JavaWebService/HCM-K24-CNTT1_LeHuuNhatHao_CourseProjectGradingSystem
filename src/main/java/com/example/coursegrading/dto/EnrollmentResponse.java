package com.example.coursegrading.dto;

import com.example.coursegrading.model.Enrollment;
import java.time.LocalDateTime;

public record EnrollmentResponse(Long id, Long courseId, String courseCode, String courseName, LocalDateTime enrolledAt) {
    public static EnrollmentResponse from(Enrollment enrollment) {
        return new EnrollmentResponse(enrollment.getId(), enrollment.getCourse().getId(), enrollment.getCourse().getCourseCode(), enrollment.getCourse().getCourseName(), enrollment.getEnrolledAt());
    }
}
