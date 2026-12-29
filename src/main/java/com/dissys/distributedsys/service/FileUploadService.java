package com.dissys.distributedsys.service;

import com.dissys.distributedsys.entity.FileMetadata;
import com.dissys.distributedsys.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class FileUploadService {

    private final LocalFileStorageService localFileStorageService;
    private final FileMetadataService fileMetadataService;
    private final UserService userService;

    public FileUploadService(LocalFileStorageService localFileStorageService, FileMetadataService fileMetadataService, UserService userService) {
        this.localFileStorageService = localFileStorageService;
        this.fileMetadataService = fileMetadataService;
        this.userService = userService;
    }

    public FileMetadata upload(MultipartFile file, Long ownerId) throws IOException {
        if(file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file must not be empty");
        }
        if(ownerId == null) {
            throw new IllegalArgumentException("Owner id must not be null");
        }
        String originalFileName = file.getOriginalFilename();

        if(originalFileName == null || originalFileName.isBlank()) {
            throw new IllegalArgumentException("Uploaded file must have a valid name");
        }
        User owner = userService.findById(ownerId);
        // save actual bytes first and receive generated storage path

        String filePath = localFileStorageService.store(file);
        try {
            FileMetadata fileMetadata = new FileMetadata();
            fileMetadata.setOriginalFileName(file.getOriginalFilename());
            fileMetadata.setFilePath(filePath);
            fileMetadata.setFileSize(file.getSize());
            fileMetadata.setFileType(file.getContentType());
            fileMetadata.setOwner(owner);
            return fileMetadataService.saveFileMetadata(fileMetadata);
        } catch (RuntimeException exception) {
            // remove physical file if metadata save fails
            try {
                localFileStorageService.delete(filePath);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
    }

    public void delete(FileMetadata fileMetadata) throws IOException {
        localFileStorageService.delete(fileMetadata.getFilePath());
        fileMetadataService.deleteById(fileMetadata.getFileId());
    }
}
