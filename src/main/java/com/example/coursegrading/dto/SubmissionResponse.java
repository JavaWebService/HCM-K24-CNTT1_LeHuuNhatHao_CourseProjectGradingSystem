package com.example.coursegrading.dto;

import com.example.coursegrading.model.Submission;
import com.example.coursegrading.model.SubmissionStatus;
import java.time.LocalDateTime;

public record SubmissionResponse(Long id, Long studentId, String studentUsername, String studentFullName, Long courseId, String courseCode, String courseName, String repositoryUrl, String reportUrl, String originalFileName, SubmissionStatus status, Double score, String feedback, String gradedBy, LocalDateTime submittedAt, LocalDateTime gradedAt) {
    public static SubmissionResponse from(Submission submission) {
        return new SubmissionResponse(
                submission.getId(),
                submission.getStudent().getId(),
                submission.getStudent().getUsername(),
                submission.getStudent().getFullName(),
                submission.getCourse().getId(),
                submission.getCourse().getCourseCode(),
                submission.getCourse().getCourseName(),
                submission.getRepositoryUrl(),
                submission.getReportUrl(),
                submission.getOriginalFileName(),
                submission.getStatus(),
                submission.getScore(),
                submission.getFeedback(),
                submission.getGradedBy() == null ? null : submission.getGradedBy().getUsername(),
                submission.getSubmittedAt(),
                submission.getGradedAt()
        );
    }
}
