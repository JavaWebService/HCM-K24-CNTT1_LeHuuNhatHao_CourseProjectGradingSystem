package com.example.coursegrading.repository;

import com.example.coursegrading.model.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    boolean existsByStudent_IdAndCourse_Id(Long studentId, Long courseId);
    Optional<Submission> findByIdAndStudent_Username(Long id, String username);
    List<Submission> findByStudent_UsernameOrderBySubmittedAtDesc(String username);
    List<Submission> findByCourse_IdOrderBySubmittedAtDesc(Long courseId);
}
