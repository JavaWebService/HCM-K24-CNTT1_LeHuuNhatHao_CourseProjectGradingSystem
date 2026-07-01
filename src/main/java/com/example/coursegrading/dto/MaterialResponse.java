package com.example.coursegrading.dto;

import com.example.coursegrading.model.LectureMaterial;
import java.time.LocalDateTime;

public record MaterialResponse(Long id, Long courseId, String courseCode, String title, String originalFileName, String fileUrl, String uploadedBy, LocalDateTime uploadedAt) {
    public static MaterialResponse from(LectureMaterial material) {
        return new MaterialResponse(material.getId(), material.getCourse().getId(), material.getCourse().getCourseCode(), material.getTitle(), material.getOriginalFileName(), material.getFileUrl(), material.getUploadedBy().getUsername(), material.getUploadedAt());
    }
}
