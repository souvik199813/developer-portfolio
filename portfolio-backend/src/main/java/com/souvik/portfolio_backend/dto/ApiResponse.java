package com.souvik.portfolio_backend.dto;

import java.time.Instant;

/** Success envelope. HTTP status is chosen by the controller. */
public record ApiResponse<T>(boolean success, String message, T data, Instant timestamp) {
    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data, Instant.now());
    }
    public static ApiResponse<Void> ok(String message) {
        return ok(message, null);
    }
}
