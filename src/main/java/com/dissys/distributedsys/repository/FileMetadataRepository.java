package com.dissys.distributedsys.repository;

import com.dissys.distributedsys.entity.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FileMetadataRepository extends JpaRepository<FileMetadata, Long> {
    List<FileMetadata> findByOwner_UserId(Long userId);
}
