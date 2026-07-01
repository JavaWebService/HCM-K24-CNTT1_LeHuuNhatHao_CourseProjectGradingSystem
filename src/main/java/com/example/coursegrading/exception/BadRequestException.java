package com.example.coursegrading.exception;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}
