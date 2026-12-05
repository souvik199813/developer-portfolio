package com.souvik.portfolio_backend.dto;

/** Never include a rejected value (it may be a password or other secret). */
public record FieldViolation(String field, String message) {}
