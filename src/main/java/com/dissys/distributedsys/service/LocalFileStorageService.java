package com.dissys.distributedsys.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class LocalFileStorageService {
    // Implementation for local file storage
    private final Path storageDirectory = Paths.get("storage");

    public LocalFileStorageService() throws IOException {
        Files.createDirectories(storageDirectory);
    }

    public String store(MultipartFile file) throws IOException {
        String originalFileName = file.getOriginalFilename();
        if(originalFileName == null || originalFileName.isBlank()){
            throw new IllegalArgumentException("Uploaded file must have a valid name");
        }
        String safeFileName = Paths.get(originalFileName).getFileName().toString(); // Prevent directory traversal
        String storedFileName = UUID.randomUUID() + "_" + safeFileName;
        Path targetPath = storageDirectory.resolve(storedFileName);
        try (var inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetPath);
        }
        return targetPath.toString();
    }

    public byte[] load(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if(!Files.exists(path) || !Files.isReadable(path)){
            throw new IOException("Storage file not found: " + filePath);
        }
        return Files.readAllBytes(path);
    }

    public void delete(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if(Files.exists(path)) {
            Files.delete(path);
        }
    }
}
