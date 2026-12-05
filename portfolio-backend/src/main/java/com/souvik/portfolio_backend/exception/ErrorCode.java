package com.souvik.portfolio_backend.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Authentication failed."),
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "The request is invalid."),
    NOT_FOUND(HttpStatus.NOT_FOUND, "The requested resource was not found."),
    CONFLICT(HttpStatus.CONFLICT, "The operation conflicts with existing data."),
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Request validation failed."),
    CONCURRENT_UPDATE(HttpStatus.CONFLICT, "The record changed. Reload and try again."),
    DATA_CONFLICT(HttpStatus.CONFLICT, "The operation violates a data constraint.");

    private final HttpStatus status;
    private final String message;
    ErrorCode(HttpStatus status, String message) { this.status = status; this.message = message; }
    public HttpStatus status() { return status; }
    public String message() { return message; }
}
