package com.storage.distributedstorageapp.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FileUploadResponse {

    private final String fileName;
    private final String contentType;
    private final long size;
}
