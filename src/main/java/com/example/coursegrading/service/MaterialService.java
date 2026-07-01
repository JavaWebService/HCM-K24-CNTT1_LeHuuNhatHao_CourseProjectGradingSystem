package com.example.coursegrading.service;

import com.example.coursegrading.dto.MaterialResponse;
import com.example.coursegrading.exception.BadRequestException;
import com.example.coursegrading.exception.ResourceNotFoundException;
import com.example.coursegrading.model.Course;
import com.example.coursegrading.model.LectureMaterial;
import com.example.coursegrading.model.Role;
import com.example.coursegrading.model.User;
import com.example.coursegrading.repository.LectureMaterialRepository;
import com.example.coursegrading.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class MaterialService {
    private final LectureMaterialRepository lectureMaterialRepository;
    private final UserRepository userRepository;
    private final CourseService courseService;
    private final FileStorageService fileStorageService;

    public MaterialService(LectureMaterialRepository lectureMaterialRepository, UserRepository userRepository, CourseService courseService, FileStorageService fileStorageService) {
        this.lectureMaterialRepository = lectureMaterialRepository;
        this.userRepository = userRepository;
        this.courseService = courseService;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public MaterialResponse upload(String lecturerUsername, Long courseId, String title, MultipartFile file) {
        User lecturer = userRepository.findByUsername(lecturerUsername).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (lecturer.getRole() != Role.LECTURER) {
            throw new BadRequestException("Only lecturer accounts can upload materials");
        }
        Course course = courseService.findCourse(courseId);
        FileStorageService.StoredFile storedFile = fileStorageService.store("materials", file);
        LectureMaterial material = new LectureMaterial();
        material.setCourse(course);
        material.setUploadedBy(lecturer);
        material.setTitle(title.trim());
        material.setOriginalFileName(storedFile.originalFileName());
        material.setFileUrl(storedFile.fileUrl());
        return MaterialResponse.from(lectureMaterialRepository.save(material));
    }

    @Transactional(readOnly = true)
    public List<MaterialResponse> getByCourse(Long courseId) {
        courseService.findCourse(courseId);
        return lectureMaterialRepository.findByCourse_IdOrderByUploadedAtDesc(courseId).stream().map(MaterialResponse::from).toList();
    }
}
