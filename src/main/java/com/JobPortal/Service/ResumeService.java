
package com.JobPortal.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ResumeService {

    private final Path uploadPath = Paths.get("uploads/resumes")
            .toAbsolutePath().normalize();

    public String uploadResume(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please select a resume file");
        }

        if (!"application/pdf".equalsIgnoreCase(file.getContentType())) {
            throw new RuntimeException("Only PDF files are allowed");
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null
                || !originalFileName.toLowerCase().endsWith(".pdf")) {
            throw new RuntimeException("Only PDF files are allowed");
        }

        Files.createDirectories(uploadPath);

        String fileName = UUID.randomUUID() + ".pdf";

        Path destination = uploadPath.resolve(fileName).normalize();

        Files.copy(file.getInputStream(), destination,
                StandardCopyOption.REPLACE_EXISTING);

        return fileName;
    }

    public Resource downloadResume(String fileName) throws IOException {

        if (fileName == null || !fileName.matches("[a-fA-F0-9-]+\\.pdf")) {
            throw new RuntimeException("Invalid resume file name");
        }

        Path filePath = uploadPath.resolve(fileName).normalize();

        if (!filePath.startsWith(uploadPath) || !Files.exists(filePath)) {
            throw new RuntimeException("Resume file not found");
        }

        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            throw new RuntimeException("Resume file cannot be read");
        }

        return resource;
    }

    public void deleteResume(String fileName) throws IOException {

        if (fileName == null || fileName.isBlank()) {
            return;
        }

        if (!fileName.matches("[a-fA-F0-9-]+\\.pdf")) {
            throw new RuntimeException("Invalid resume file name");
        }

        Path filePath = uploadPath.resolve(fileName).normalize();

        if (!filePath.startsWith(uploadPath)) {
            throw new RuntimeException("Invalid resume file path");
        }

        Files.deleteIfExists(filePath);
    }
}
