package com.souvik.portfolio_backend.dto;
import jakarta.validation.constraints.*;
public record ContactSubmitRequest(@NotBlank @Size(max=150) String senderName,@NotBlank @Email @Size(max=254) String senderEmail,@Size(max=250) String subject,@NotBlank @Size(max=5000) String message) {}
