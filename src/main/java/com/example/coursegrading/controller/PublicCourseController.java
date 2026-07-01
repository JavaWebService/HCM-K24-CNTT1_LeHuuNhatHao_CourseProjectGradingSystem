package com.example.coursegrading.controller;

import com.example.coursegrading.dto.ApiResponse;
import com.example.coursegrading.dto.CourseResponse;
import com.example.coursegrading.dto.PageResponse;
import com.example.coursegrading.service.CourseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/courses")
public class PublicCourseController {
    private final CourseService courseService;

    public PublicCourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CourseResponse>>> getPublicCourses(@RequestParam(defaultValue = "") String keyword, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Courses retrieved successfully", courseService.getPublicCourses(keyword, page, size)));
    }
}
