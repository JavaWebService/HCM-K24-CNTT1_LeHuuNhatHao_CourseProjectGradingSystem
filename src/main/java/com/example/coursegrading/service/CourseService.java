package com.example.coursegrading.service;

import com.example.coursegrading.dto.CourseRequest;
import com.example.coursegrading.dto.CourseResponse;
import com.example.coursegrading.dto.PageResponse;
import com.example.coursegrading.exception.ConflictException;
import com.example.coursegrading.exception.ResourceNotFoundException;
import com.example.coursegrading.model.Course;
import com.example.coursegrading.repository.CourseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourseService {
    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<CourseResponse> getAll(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Course> courses = keyword == null || keyword.isBlank()
                ? courseRepository.findAll(pageable)
                : courseRepository.findByCourseNameContainingIgnoreCaseOrCourseCodeContainingIgnoreCase(keyword.trim(), keyword.trim(), pageable);
        return toPage(courses);
    }

    @Transactional(readOnly = true)
    public PageResponse<CourseResponse> getPublicCourses(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Course> courses = keyword == null || keyword.isBlank()
                ? courseRepository.findByActiveTrue(pageable)
                : courseRepository.searchActiveCourses(keyword.trim(), pageable);
        return toPage(courses);
    }

    @Transactional(readOnly = true)
    public CourseResponse getById(Long id) {
        return CourseResponse.from(findCourse(id));
    }

    @Transactional
    public CourseResponse create(CourseRequest request) {
        if (courseRepository.existsByCourseCode(request.courseCode().trim())) {
            throw new ConflictException("Course code already exists");
        }
        Course course = new Course(request.courseCode().trim().toUpperCase(), request.courseName().trim(), request.description(), request.credits(), request.submissionDeadline());
        course.setActive(request.active());
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse update(Long id, CourseRequest request) {
        Course course = findCourse(id);
        courseRepository.findByCourseCode(request.courseCode().trim()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ConflictException("Course code already exists");
            }
        });
        course.setCourseCode(request.courseCode().trim().toUpperCase());
        course.setCourseName(request.courseName().trim());
        course.setDescription(request.description());
        course.setCredits(request.credits());
        course.setSubmissionDeadline(request.submissionDeadline());
        course.setActive(request.active());
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    public void deactivate(Long id) {
        Course course = findCourse(id);
        course.setActive(false);
        courseRepository.save(course);
    }

    public Course findCourse(Long id) {
        return courseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
    }

    private PageResponse<CourseResponse> toPage(Page<Course> courses) {
        return new PageResponse<>(courses.getContent().stream().map(CourseResponse::from).toList(), courses.getNumber(), courses.getSize(), courses.getTotalElements(), courses.getTotalPages(), courses.isFirst(), courses.isLast());
    }
}
