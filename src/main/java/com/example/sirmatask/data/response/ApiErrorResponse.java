package com.example.sirmatask.data.response;

import java.time.Instant;

public record ApiErrorResponse(
        String errorCode,
        String message,
        int status,
        Instant timestamp
) {
}