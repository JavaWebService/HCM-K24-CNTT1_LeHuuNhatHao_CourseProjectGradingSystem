package com.example.coursegrading.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    StoredFile store(String folder, MultipartFile file);
    StoredFile store(String folder, String filename, byte[] content);

    record StoredFile(String originalFileName, String fileUrl) {
    }
}
