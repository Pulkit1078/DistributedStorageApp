package com.dissys.distributedsys.exception;

public class FileMetadataNotFoundException extends RuntimeException {

    public FileMetadataNotFoundException(Long fileId) {
        super("File metadata not found for id: " + fileId);
    }

}
