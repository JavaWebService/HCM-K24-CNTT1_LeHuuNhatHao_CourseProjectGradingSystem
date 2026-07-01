package com.example.coursegrading.service;

import com.example.coursegrading.dto.CourseRequest;
import com.example.coursegrading.dto.CourseResponse;
import com.example.coursegrading.exception.ConflictException;
import com.example.coursegrading.exception.ResourceNotFoundException;
import com.example.coursegrading.model.Course;
import com.example.coursegrading.repository.CourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {
    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    private Course course;
    private CourseRequest request;

    @BeforeEach
    void setUp() {
        course = new Course("JAVA-WEB", "Java Web Service", "Description", 3, LocalDateTime.now().plusDays(7));
        course.setId(1L);
        request = new CourseRequest("JAVA-WEB", "Java Web Service", "Description", 3, LocalDateTime.now().plusDays(7), true);
    }

    @Test
    void createCourse_ReturnsCreatedCourse() {
        when(courseRepository.existsByCourseCode(anyString())).thenReturn(false);
        when(courseRepository.save(any(Course.class))).thenReturn(course);

        CourseResponse response = courseService.create(request);

        assertEquals(1L, response.id());
        assertEquals("JAVA-WEB", response.courseCode());
        verify(courseRepository).save(any(Course.class));
    }

    @Test
    void createCourse_WhenCodeExists_ThrowsConflictException() {
        when(courseRepository.existsByCourseCode("JAVA-WEB")).thenReturn(true);

        assertThrows(ConflictException.class, () -> courseService.create(request));
        verify(courseRepository, never()).save(any());
    }

    @Test
    void getById_WhenFound_ReturnsCourse() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

        CourseResponse response = courseService.getById(1L);

        assertEquals("Java Web Service", response.courseName());
    }

    @Test
    void getById_WhenNotFound_ThrowsResourceNotFoundException() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> courseService.getById(99L));
    }

    @Test
    void deactivate_SetsCourseInactive() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(courseRepository.save(course)).thenReturn(course);

        courseService.deactivate(1L);

        assertFalse(course.isActive());
        verify(courseRepository).save(course);
    }
}
