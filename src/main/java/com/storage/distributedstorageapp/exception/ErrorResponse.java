package com.storage.distributedstorageapp.exception;

import java.time.Instant;

public record ErrorResponse(
        String message,
        int status,
        String error,
        Instant timestamp
) {
}
