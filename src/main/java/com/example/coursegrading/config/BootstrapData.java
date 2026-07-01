package com.example.coursegrading.config;

import com.example.coursegrading.model.Course;
import com.example.coursegrading.model.Role;
import com.example.coursegrading.model.User;
import com.example.coursegrading.repository.CourseRepository;
import com.example.coursegrading.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class BootstrapData {
    @Bean
    CommandLineRunner initData(UserRepository userRepository, CourseRepository courseRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            User admin = userRepository.findByUsername("admin").orElseGet(() -> userRepository.save(new User("admin", passwordEncoder.encode("admin123"), "System Administrator", "admin@example.com", Role.ADMIN, true)));
            User lecturer = userRepository.findByUsername("lecturer").orElseGet(() -> userRepository.save(new User("lecturer", passwordEncoder.encode("lecturer123"), "Nguyen Van Lecturer", "lecturer@example.com", Role.LECTURER, true)));
            User student = userRepository.findByUsername("student").orElseGet(() -> userRepository.save(new User("student", passwordEncoder.encode("student123"), "Tran Thi Student", "student@example.com", Role.STUDENT, true)));

            courseRepository.findByCourseCode("JAVA-WEB").orElseGet(() -> courseRepository.save(new Course("JAVA-WEB", "Java Web Service", "Spring Boot RESTful API, Security and JPA", 3, LocalDateTime.now().plusDays(14))));
            courseRepository.findByCourseCode("DATABASE").orElseGet(() -> courseRepository.save(new Course("DATABASE", "Database Systems", "SQL and database design", 3, LocalDateTime.now().plusDays(21))));
        };
    }
}
