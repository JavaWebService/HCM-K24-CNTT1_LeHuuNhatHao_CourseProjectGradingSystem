package com.example.coursegrading.controller;

import com.example.coursegrading.dto.*;
import com.example.coursegrading.service.EnrollmentService;
import com.example.coursegrading.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/student")
public class StudentController {
    private final EnrollmentService enrollmentService;
    private final SubmissionService submissionService;

    public StudentController(EnrollmentService enrollmentService, SubmissionService submissionService) {
        this.enrollmentService = enrollmentService;
        this.submissionService = submissionService;
    }

    @PostMapping("/courses/{courseId}/enroll")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enroll(@PathVariable Long courseId, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Enrolled in course successfully", enrollmentService.enroll(authentication.getName(), courseId)));
    }

    @GetMapping("/enrollments")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getMyEnrollments(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Enrollments retrieved successfully", enrollmentService.getMyEnrollments(authentication.getName())));
    }

    @PostMapping("/submissions/repository")
    public ResponseEntity<ApiResponse<SubmissionResponse>> submitRepository(@Valid @RequestBody RepositorySubmissionRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Repository submitted successfully", submissionService.submitRepository(authentication.getName(), request)));
    }

    @PostMapping(value = "/submissions/upload", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<SubmissionResponse>> uploadSubmission(
            @RequestParam Long courseId, 
            @RequestParam(required = false) MultipartFile file, 
            @RequestParam(required = false) List<MultipartFile> files, 
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Report uploaded successfully", submissionService.uploadReport(authentication.getName(), courseId, file, files)));
    }

    @GetMapping("/submissions")
    public ResponseEntity<ApiResponse<List<SubmissionResponse>>> getMySubmissions(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Submissions retrieved successfully", submissionService.getMySubmissions(authentication.getName())));
    }
}
