package com.example.coursegrading.repository;

import com.example.coursegrading.model.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    boolean existsByCourseCode(String courseCode);
    Optional<Course> findByCourseCode(String courseCode);
    Page<Course> findByCourseNameContainingIgnoreCaseOrCourseCodeContainingIgnoreCase(String courseName, String courseCode, Pageable pageable);
    Page<Course> findByActiveTrue(Pageable pageable);

    @Query("select c from Course c where c.active = true and (lower(c.courseName) like lower(concat('%', :keyword, '%')) or lower(c.courseCode) like lower(concat('%', :keyword, '%')))")
    Page<Course> searchActiveCourses(@Param("keyword") String keyword, Pageable pageable);
}
