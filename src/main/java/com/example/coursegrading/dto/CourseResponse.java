package com.example.coursegrading.dto;

import com.example.coursegrading.model.Course;
import java.time.LocalDateTime;

public record CourseResponse(Long id, String courseCode, String courseName, String description, Integer credits, LocalDateTime submissionDeadline, boolean active, LocalDateTime createdAt) {
    public static CourseResponse from(Course course) {
        return new CourseResponse(course.getId(), course.getCourseCode(), course.getCourseName(), course.getDescription(), course.getCredits(), course.getSubmissionDeadline(), course.isActive(), course.getCreatedAt());
    }
}
