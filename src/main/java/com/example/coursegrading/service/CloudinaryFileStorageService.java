package com.example.coursegrading.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.coursegrading.exception.BadRequestException;
import com.example.coursegrading.exception.StorageUnavailableException;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@Profile("cloudinary")
public class CloudinaryFileStorageService implements FileStorageService {
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "doc", "docx", "zip", "rar");
    private final Cloudinary cloudinary;

    public CloudinaryFileStorageService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    @Override
    public StoredFile store(String folder, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("A non-empty file is required");
        }
        if (file.getSize() > 15L * 1024 * 1024) {
            throw new BadRequestException("Uploaded file cannot exceed 15MB");
        }
        String originalName = file.getOriginalFilename() == null ? "file" : Path.of(file.getOriginalFilename()).getFileName().toString();
        String extension = extensionOf(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Only PDF, DOC, DOCX, ZIP and RAR files are allowed");
        }
        try {
            String publicId = UUID.randomUUID().toString() + "-" + originalName;
            Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap("resource_type", "raw", "folder", folder, "public_id", publicId));
            Object secureUrl = result.get("secure_url");
            if (secureUrl == null) {
                throw new StorageUnavailableException("Cloud storage did not return a secure URL");
            }
            return new StoredFile(originalName, secureUrl.toString());
        } catch (IOException exception) {
            throw new StorageUnavailableException("Cloud storage upload failed");
        }
    }

    @Override
    public StoredFile store(String folder, String filename, byte[] content) {
        if (content == null || content.length == 0) {
            throw new BadRequestException("A non-empty file is required");
        }
        if (content.length > 15L * 1024 * 1024) {
            throw new BadRequestException("Uploaded file cannot exceed 15MB");
        }
        String extension = extensionOf(filename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Only PDF, DOC, DOCX, ZIP and RAR files are allowed");
        }
        try {
            String publicId = UUID.randomUUID().toString() + "-" + filename;
            Map<?, ?> result = cloudinary.uploader().upload(content, ObjectUtils.asMap("resource_type", "raw", "folder", folder, "public_id", publicId));
            Object secureUrl = result.get("secure_url");
            if (secureUrl == null) {
                throw new StorageUnavailableException("Cloud storage did not return a secure URL");
            }
            return new StoredFile(filename, secureUrl.toString());
        } catch (IOException exception) {
            throw new StorageUnavailableException("Cloud storage upload failed");
        }
    }

    private String extensionOf(String filename) {
        int index = filename.lastIndexOf('.');
        return index < 0 ? "" : filename.substring(index + 1).toLowerCase(Locale.ROOT);
    }
}
