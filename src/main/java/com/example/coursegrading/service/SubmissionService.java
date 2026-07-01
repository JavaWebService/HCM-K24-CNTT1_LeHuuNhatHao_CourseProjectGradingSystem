package com.example.coursegrading.service;

import com.example.coursegrading.dto.GradeRequest;
import com.example.coursegrading.dto.RepositorySubmissionRequest;
import com.example.coursegrading.dto.SubmissionResponse;
import com.example.coursegrading.exception.BadRequestException;
import com.example.coursegrading.exception.ConflictException;
import com.example.coursegrading.exception.ResourceNotFoundException;
import com.example.coursegrading.model.*;
import com.example.coursegrading.repository.SubmissionRepository;
import com.example.coursegrading.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SubmissionService {
    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final FileStorageService fileStorageService;

    public SubmissionService(SubmissionRepository submissionRepository, UserRepository userRepository, CourseService courseService, EnrollmentService enrollmentService, FileStorageService fileStorageService) {
        this.submissionRepository = submissionRepository;
        this.userRepository = userRepository;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public SubmissionResponse submitRepository(String username, RepositorySubmissionRequest request) {
        User student = findUserByUsername(username);
        Course course = courseService.findCourse(request.courseId());
        Submission submission = createSubmission(student, course);
        submission.setRepositoryUrl(request.repositoryUrl().trim());
        return SubmissionResponse.from(submissionRepository.save(submission));
    }

    @Transactional
    public SubmissionResponse uploadReport(String username, Long courseId, MultipartFile file, List<MultipartFile> files) {
        User student = findUserByUsername(username);
        Course course = courseService.findCourse(courseId);
        Submission submission = createSubmission(student, course);
        
        FileStorageService.StoredFile storedFile;
        if (files != null && files.size() > 1) {
            try {
                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                try (java.util.zip.ZipOutputStream zos = new java.util.zip.ZipOutputStream(baos)) {
                    for (MultipartFile f : files) {
                        if (!f.isEmpty()) {
                            // If webkitdirectory is used, getOriginalFilename() returns the relative path which is perfect for zipping
                            zos.putNextEntry(new java.util.zip.ZipEntry(f.getOriginalFilename() != null ? f.getOriginalFilename() : f.getName()));
                            zos.write(f.getBytes());
                            zos.closeEntry();
                        }
                    }
                }
                storedFile = fileStorageService.store("submissions", "submission.zip", baos.toByteArray());
            } catch (java.io.IOException e) {
                throw new BadRequestException("Could not zip uploaded folder");
            }
        } else {
            MultipartFile actualFile = (file != null) ? file : (files != null && !files.isEmpty() ? files.get(0) : null);
            if (actualFile == null) {
                throw new BadRequestException("No file provided");
            }
            storedFile = fileStorageService.store("submissions", actualFile);
        }

        submission.setOriginalFileName(storedFile.originalFileName());
        submission.setReportUrl(storedFile.fileUrl());
        return SubmissionResponse.from(submissionRepository.save(submission));
    }

    @Transactional(readOnly = true)
    public List<SubmissionResponse> getMySubmissions(String username) {
        return submissionRepository.findByStudent_UsernameOrderBySubmittedAtDesc(username).stream().map(SubmissionResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<SubmissionResponse> getSubmissionsForCourse(Long courseId) {
        courseService.findCourse(courseId);
        return submissionRepository.findByCourse_IdOrderBySubmittedAtDesc(courseId).stream().map(SubmissionResponse::from).toList();
    }

    @Transactional
    public SubmissionResponse grade(String lecturerUsername, GradeRequest request) {
        User lecturer = findUserByUsername(lecturerUsername);
        if (lecturer.getRole() != Role.LECTURER) {
            throw new BadRequestException("Only lecturer accounts can grade submissions");
        }
        Submission submission = submissionRepository.findById(request.submissionId())
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + request.submissionId()));
        if (submission.getStatus() != SubmissionStatus.SUBMITTED && submission.getStatus() != SubmissionStatus.LATE) {
            throw new BadRequestException("Submission must be in SUBMITTED or LATE state before grading");
        }
        submission.setScore(request.score());
        submission.setFeedback(request.feedback().trim());
        submission.setGradedBy(lecturer);
        submission.setGradedAt(LocalDateTime.now());
        submission.setStatus(SubmissionStatus.GRADED);
        return SubmissionResponse.from(submissionRepository.save(submission));
    }

    private Submission createSubmission(User student, Course course) {
        if (student.getRole() != Role.STUDENT) {
            throw new BadRequestException("Only student accounts can submit projects");
        }
        if (!course.isActive()) {
            throw new BadRequestException("Course is inactive");
        }
        if (!enrollmentService.isEnrolled(student.getId(), course.getId())) {
            throw new BadRequestException("Student must enroll in the course before submitting");
        }
        if (submissionRepository.existsByStudent_IdAndCourse_Id(student.getId(), course.getId())) {
            throw new ConflictException("Student has already submitted a project for this course");
        }
        Submission submission = new Submission();
        submission.setStudent(student);
        submission.setCourse(course);
        submission.setSubmittedAt(LocalDateTime.now());
        boolean late = course.getSubmissionDeadline() != null && LocalDateTime.now().isAfter(course.getSubmissionDeadline());
        submission.setStatus(late ? SubmissionStatus.LATE : SubmissionStatus.SUBMITTED);
        return submission;
    }

    private User findUserByUsername(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
