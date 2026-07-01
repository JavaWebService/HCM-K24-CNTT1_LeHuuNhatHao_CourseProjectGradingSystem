package com.example.coursegrading.aspect;

import com.example.coursegrading.dto.SubmissionResponse;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {
    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    @Before("execution(* com.example.coursegrading.controller..*(..))")
    public void logControllerRequest(JoinPoint joinPoint) {
        log.info("Request received by {}", joinPoint.getSignature().toShortString());
    }

    @Around("execution(* com.example.coursegrading.service..*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startedAt = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            log.info("Service {} completed in {} ms", joinPoint.getSignature().toShortString(), System.currentTimeMillis() - startedAt);
            return result;
        } catch (Throwable throwable) {
            log.error("Service {} failed after {} ms: {}", joinPoint.getSignature().toShortString(), System.currentTimeMillis() - startedAt, throwable.getMessage());
            throw throwable;
        }
    }

    @AfterReturning(pointcut = "execution(* com.example.coursegrading.service.SubmissionService.grade(..))", returning = "result")
    public void logGradeEvent(JoinPoint joinPoint, Object result) {
        if (result instanceof SubmissionResponse submission) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String lecturer = authentication == null ? "unknown" : authentication.getName();
            log.info("Lecturer {} graded Submission {} with Score {}", lecturer, submission.id(), submission.score());
        }
    }

    @AfterThrowing(pointcut = "execution(* com.example.coursegrading.service..*(..))", throwing = "exception")
    public void logServiceException(JoinPoint joinPoint, Throwable exception) {
        log.warn("Exception in {}: {}", joinPoint.getSignature().toShortString(), exception.getMessage());
    }
}
