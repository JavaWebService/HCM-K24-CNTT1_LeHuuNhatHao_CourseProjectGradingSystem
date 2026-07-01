package com.example.coursegrading.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "submissions", uniqueConstraints = @UniqueConstraint(name = "uk_submission_student_course", columnNames = {"student_id", "course_id"}))
public class Submission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(length = 1000)
    private String repositoryUrl;

    @Column(length = 1000)
    private String reportUrl;

    private String originalFileName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubmissionStatus status = SubmissionStatus.PENDING;

    private Double score;

    @Column(length = 2000)
    private String feedback;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "graded_by_id")
    private User gradedBy;

    private LocalDateTime submittedAt;
    private LocalDateTime gradedAt;

    public Submission() {
    }

    public Long getId() { return id; }
    public User getStudent() { return student; }
    public Course getCourse() { return course; }
    public String getRepositoryUrl() { return repositoryUrl; }
    public String getReportUrl() { return reportUrl; }
    public String getOriginalFileName() { return originalFileName; }
    public SubmissionStatus getStatus() { return status; }
    public Double getScore() { return score; }
    public String getFeedback() { return feedback; }
    public User getGradedBy() { return gradedBy; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public LocalDateTime getGradedAt() { return gradedAt; }
    public void setId(Long id) { this.id = id; }
    public void setStudent(User student) { this.student = student; }
    public void setCourse(Course course) { this.course = course; }
    public void setRepositoryUrl(String repositoryUrl) { this.repositoryUrl = repositoryUrl; }
    public void setReportUrl(String reportUrl) { this.reportUrl = reportUrl; }
    public void setOriginalFileName(String originalFileName) { this.originalFileName = originalFileName; }
    public void setStatus(SubmissionStatus status) { this.status = status; }
    public void setScore(Double score) { this.score = score; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
    public void setGradedBy(User gradedBy) { this.gradedBy = gradedBy; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public void setGradedAt(LocalDateTime gradedAt) { this.gradedAt = gradedAt; }
}
