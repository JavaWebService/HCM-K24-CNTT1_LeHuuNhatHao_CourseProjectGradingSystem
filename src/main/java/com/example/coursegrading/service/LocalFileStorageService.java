package com.example.coursegrading.service;

import com.example.coursegrading.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@Profile("!cloudinary")
public class LocalFileStorageService implements FileStorageService {
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "doc", "docx", "zip", "rar");
    private final Path root;

    public LocalFileStorageService(@Value("${app.storage.local-directory}") String uploadDirectory) {
        this.root = Path.of(uploadDirectory).toAbsolutePath().normalize();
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
        String extension = getExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Only PDF, DOC, DOCX, ZIP and RAR files are allowed");
        }
        try {
            Path folderPath = root.resolve(folder).normalize();
            Files.createDirectories(folderPath);
            String savedName = UUID.randomUUID() + "." + extension;
            Path destination = folderPath.resolve(savedName).normalize();
            if (!destination.startsWith(root)) {
                throw new BadRequestException("Invalid storage path");
            }
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            return new StoredFile(originalName, "/files/" + folder + "/" + savedName);
        } catch (IOException exception) {
            throw new BadRequestException("Could not store uploaded file");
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
        String extension = getExtension(filename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Only PDF, DOC, DOCX, ZIP and RAR files are allowed");
        }
        try {
            Path folderPath = root.resolve(folder).normalize();
            Files.createDirectories(folderPath);
            String savedName = UUID.randomUUID() + "." + extension;
            Path destination = folderPath.resolve(savedName).normalize();
            if (!destination.startsWith(root)) {
                throw new BadRequestException("Invalid storage path");
            }
            Files.write(destination, content);
            return new StoredFile(filename, "/files/" + folder + "/" + savedName);
        } catch (IOException exception) {
            throw new BadRequestException("Could not store uploaded file");
        }
    }

    private String getExtension(String fileName) {
        int index = fileName.lastIndexOf('.');
        return index < 0 ? "" : fileName.substring(index + 1).toLowerCase(Locale.ROOT);
    }
}
