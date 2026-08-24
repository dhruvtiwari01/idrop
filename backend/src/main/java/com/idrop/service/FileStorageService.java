package com.idrop.service;

import com.idrop.dto.FileUploadResponse;
import com.idrop.exception.AppException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.Set;

@Service
public class FileStorageService {
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "application/pdf");
    @Value("${app.upload-dir:uploads}") private String uploadDir;

    public FileUploadResponse store(MultipartFile file) {
        if (file.isEmpty()) {
            throw new AppException("Upload file is empty", HttpStatus.BAD_REQUEST);
        }
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new AppException("Only JPG, PNG and PDF uploads are allowed", HttpStatus.BAD_REQUEST);
        }
        try {
            Path root = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(root);
            String originalName = file.getOriginalFilename() == null ? "upload.bin" : file.getOriginalFilename();
            String safeName = System.currentTimeMillis() + "-" + originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
            Path target = root.resolve(safeName).normalize();
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return new FileUploadResponse(safeName, file.getContentType(), file.getSize(), target.toString());
        } catch (IOException ex) {
            throw new AppException("Could not store file", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
