package com.dissys.distributedsys.controller;

import com.dissys.distributedsys.entity.FileMetadata;
import com.dissys.distributedsys.service.FileMetadataService;
import com.dissys.distributedsys.service.FileUploadService;
import com.dissys.distributedsys.service.LocalFileStorageService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileMetadataController {

    private final FileMetadataService fileMetadataService;
    private final FileUploadService fileUploadService;
    private final LocalFileStorageService localFileStorageService;

    public FileMetadataController(FileMetadataService fileMetadataService, FileUploadService fileUploadService, LocalFileStorageService localFileStorageService) {
        this.fileMetadataService = fileMetadataService;
        this.fileUploadService = fileUploadService;
        this.localFileStorageService = localFileStorageService;
    }

    @GetMapping
    public List<FileMetadata> findAll() {
        return fileMetadataService.findAll();
    }

//    @PostMapping
//    public FileMetadata createFileMetadata(@RequestBody FileMetadata fileMetadata) {
//        return fileMetadataService.saveFileMetadata(fileMetadata);
//    }

    @GetMapping("/{fileId}")
    public FileMetadata getFileById(@PathVariable Long fileId) {
        return fileMetadataService.findById(fileId);
    }

    @DeleteMapping("/{fileId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFileById(@PathVariable Long fileId) throws IOException {
        FileMetadata fileMetadata = fileMetadataService.findById(fileId);
        fileUploadService.delete(fileMetadata);
    }

    @PostMapping(path = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FileMetadata uploadFile(@RequestPart("file") MultipartFile file,
                                   @RequestParam Long ownerId) throws IOException {
        return fileUploadService.upload(file, ownerId);
    }

    @GetMapping("/{fileId}/download")
    public ResponseEntity<ByteArrayResource> downloadFile(@PathVariable Long fileId) throws IOException {
        FileMetadata fileMetadata = fileMetadataService.findById(fileId);
        byte[] fileBytes = localFileStorageService.load(fileMetadata.getFilePath());
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if(fileMetadata.getFileType() != null && !fileMetadata.getFileType().isBlank()) {
            mediaType = MediaType.parseMediaType(fileMetadata.getFileType());
        }
        ByteArrayResource resource = new ByteArrayResource(fileBytes);

        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(fileBytes.length)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileMetadata.getOriginalFileName() + "\""
                )
                .body(resource);
    }


}
