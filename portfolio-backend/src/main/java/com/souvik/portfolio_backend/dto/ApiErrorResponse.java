package com.souvik.portfolio_backend.dto;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(boolean success, int status, String code,
        String message, List<FieldViolation> errors, Instant timestamp) {
    public ApiErrorResponse {
        errors = errors == null ? List.of() : List.copyOf(errors);
    }
    public static ApiErrorResponse of(int status, String code, String message,
            List<FieldViolation> errors) {
        return new ApiErrorResponse(false, status, code, message, errors, Instant.now());
    }
}
