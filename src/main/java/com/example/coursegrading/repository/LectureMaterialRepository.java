package com.example.coursegrading.repository;

import com.example.coursegrading.model.LectureMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LectureMaterialRepository extends JpaRepository<LectureMaterial, Long> {
    List<LectureMaterial> findByCourse_IdOrderByUploadedAtDesc(Long courseId);
}
