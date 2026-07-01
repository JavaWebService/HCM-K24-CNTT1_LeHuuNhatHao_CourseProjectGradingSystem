package com.example.coursegrading.service;

import com.example.coursegrading.dto.EnrollmentResponse;
import com.example.coursegrading.exception.BadRequestException;
import com.example.coursegrading.exception.ConflictException;
import com.example.coursegrading.exception.ResourceNotFoundException;
import com.example.coursegrading.model.Course;
import com.example.coursegrading.model.Enrollment;
import com.example.coursegrading.model.User;
import com.example.coursegrading.repository.EnrollmentRepository;
import com.example.coursegrading.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseService courseService;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, UserRepository userRepository, CourseService courseService) {
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.courseService = courseService;
    }

    @Transactional
    public EnrollmentResponse enroll(String username, Long courseId) {
        User student = findStudent(username);
        Course course = courseService.findCourse(courseId);
        if (!course.isActive()) {
            throw new BadRequestException("Course is inactive");
        }
        if (enrollmentRepository.existsByStudent_IdAndCourse_Id(student.getId(), courseId)) {
            throw new ConflictException("Student has already enrolled in this course");
        }
        return EnrollmentResponse.from(enrollmentRepository.save(new Enrollment(student, course)));
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getMyEnrollments(String username) {
        return enrollmentRepository.findByStudent_UsernameOrderByEnrolledAtDesc(username).stream().map(EnrollmentResponse::from).toList();
    }

    public boolean isEnrolled(Long studentId, Long courseId) {
        return enrollmentRepository.existsByStudent_IdAndCourse_Id(studentId, courseId);
    }

    private User findStudent(String username) {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() != com.example.coursegrading.model.Role.STUDENT) {
            throw new BadRequestException("Only student accounts can enroll in courses");
        }
        return user;
    }
}
