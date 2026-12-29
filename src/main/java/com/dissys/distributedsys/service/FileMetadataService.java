package com.dissys.distributedsys.service;

import com.dissys.distributedsys.entity.FileMetadata;
import com.dissys.distributedsys.exception.FileMetadataNotFoundException;
import com.dissys.distributedsys.repository.FileMetadataRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FileMetadataService {

    private final FileMetadataRepository fileMetadataRepository;

    public FileMetadataService(FileMetadataRepository fileMetadataRepository) {
        this.fileMetadataRepository = fileMetadataRepository;
    }

    public FileMetadata saveFileMetadata(FileMetadata fileMetadata) {
        return fileMetadataRepository.save(fileMetadata);
    }

    public List<FileMetadata> findAll() {
        return fileMetadataRepository.findAll();
    }

    public FileMetadata findById(Long fileId) {
        return fileMetadataRepository.findById(fileId).orElseThrow(() -> new FileMetadataNotFoundException(fileId));
    }

    public void deleteById(Long fileId) {
        findById(fileId);
        fileMetadataRepository.deleteById(fileId);
    }

    public List<FileMetadata> findByOwnerId(Long userId) {
        return fileMetadataRepository.findByOwner_UserId(userId);
    }
}
