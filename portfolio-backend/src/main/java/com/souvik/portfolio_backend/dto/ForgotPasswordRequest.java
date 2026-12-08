package com.souvik.portfolio_backend.dto;
import jakarta.validation.constraints.*;
public record ForgotPasswordRequest(@NotBlank @Email @Size(max=254) String email){ @Override public String toString(){return "ForgotPasswordRequest[REDACTED]";} }
