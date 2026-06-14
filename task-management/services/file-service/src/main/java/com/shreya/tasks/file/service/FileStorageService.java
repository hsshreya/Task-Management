package com.shreya.tasks.file.service;

import com.shreya.tasks.file.dto.FileDtos;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.UUID;

@Service
@Slf4j
public class FileStorageService {

    @Value("${file.upload.dir:./uploads}")
    private String uploadDir;

    @Value("${file.storage.mode:local}")
    private String storageMode;

    private Path rootPath;

    @PostConstruct
    public void init() throws IOException {
        rootPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(rootPath);
        log.info("File storage initialised at {} (mode={})", rootPath, storageMode);
    }

    public FileDtos.UploadResponse store(MultipartFile file, String taskId, String uploadedBy) throws IOException {
        String fileId       = UUID.randomUUID().toString();
        String originalName = file.getOriginalFilename();
        String extension    = originalName != null && originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf('.')) : "";
        String storedName   = fileId + extension;

        Path target = rootPath.resolve(storedName).normalize();
        if (!target.startsWith(rootPath)) throw new SecurityException("Invalid file path");

        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        log.info("Stored file {} ({} bytes) for task {}", storedName, file.getSize(), taskId);

        return FileDtos.UploadResponse.builder()
                .fileId(fileId)
                .originalName(originalName)
                .contentType(file.getContentType())
                .sizeBytes(file.getSize())
                .downloadUrl("/api/files/" + fileId + "/download")
                .build();
    }

    public Resource load(String fileId) throws IOException {
        // Find file by ID prefix (handles any extension)
        try (var stream = Files.list(rootPath)) {
            Path filePath = stream
                    .filter(p -> p.getFileName().toString().startsWith(fileId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("File not found: " + fileId));
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists()) throw new IllegalArgumentException("File not found: " + fileId);
            return resource;
        }
    }

    public void delete(String fileId) throws IOException {
        try (var stream = Files.list(rootPath)) {
            stream.filter(p -> p.getFileName().toString().startsWith(fileId))
                    .findFirst()
                    .ifPresent(p -> {
                        try { Files.deleteIfExists(p); }
                        catch (IOException e) { log.warn("Could not delete {}", p); }
                    });
        }
    }
}
