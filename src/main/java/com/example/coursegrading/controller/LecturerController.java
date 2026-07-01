package com.example.coursegrading.controller;

import com.example.coursegrading.dto.*;
import com.example.coursegrading.service.MaterialService;
import com.example.coursegrading.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/lecturer")
public class LecturerController {
    private final SubmissionService submissionService;
    private final MaterialService materialService;

    public LecturerController(SubmissionService submissionService, MaterialService materialService) {
        this.submissionService = submissionService;
        this.materialService = materialService;
    }

    @PostMapping("/grades")
    public ResponseEntity<ApiResponse<SubmissionResponse>> grade(@Valid @RequestBody GradeRequest request, Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Graded successfully", submissionService.grade(authentication.getName(), request)));
    }

    @GetMapping("/submissions")
    public ResponseEntity<ApiResponse<List<SubmissionResponse>>> getSubmissions(@RequestParam Long courseId) {
        return ResponseEntity.ok(ApiResponse.success("Submissions retrieved successfully", submissionService.getSubmissionsForCourse(courseId)));
    }

    @PostMapping(value = "/materials", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<MaterialResponse>> uploadMaterial(@RequestParam Long courseId, @RequestParam String title, @RequestParam MultipartFile file, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Lecture material uploaded successfully", materialService.upload(authentication.getName(), courseId, title, file)));
    }

    @GetMapping("/materials")
    public ResponseEntity<ApiResponse<List<MaterialResponse>>> getMaterials(@RequestParam Long courseId) {
        return ResponseEntity.ok(ApiResponse.success("Lecture materials retrieved successfully", materialService.getByCourse(courseId)));
    }
}
