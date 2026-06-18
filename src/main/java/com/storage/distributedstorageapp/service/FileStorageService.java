package com.storage.distributedstorageapp.service;

import com.storage.distributedstorageapp.dto.FileUploadResponse;
import com.storage.distributedstorageapp.exception.FileNotFoundException;
import com.storage.distributedstorageapp.exception.FileStorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
public class FileStorageService {

    private final Path storageLocation;

    public FileStorageService(@Value("${storage.location}") String storageLocation) {
        this.storageLocation = Path.of(storageLocation).toAbsolutePath().normalize();
    }

    public FileUploadResponse store(MultipartFile file) {
        if (file.isEmpty()) {
            throw new FileStorageException("Cannot upload an empty file");
        }

        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null || originalFileName.isBlank()) {
            throw new FileStorageException("File name is missing");
        }

        Path destination = storageLocation.resolve(originalFileName).normalize();

        if (!destination.startsWith(storageLocation)) {
            throw new FileStorageException("Invalid file name");
        }

        try {
            Files.createDirectories(storageLocation);

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
            }

            return FileUploadResponse.builder()
                    .fileName(originalFileName)
                    .contentType(file.getContentType())
                    .size(file.getSize())
                    .build();
        } catch (IOException exception) {
            throw new FileStorageException("Failed to store file", exception);
        }
    }

    public Resource loadAsResource(String fileName) {
        try {
            Path filePath = storageLocation.resolve(fileName).normalize();

            if (!filePath.startsWith(storageLocation)) {
                throw new FileStorageException("Invalid file name");
            }

            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new FileNotFoundException("File not found: " + fileName);
            }

            return resource;
        } catch (MalformedURLException exception) {
            throw new FileStorageException("Invalid file path", exception);
        }
    }
}
