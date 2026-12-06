package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.ContentStatus;
import jakarta.validation.constraints.*;
public record ContentStatusRequest(@NotNull @PositiveOrZero Long version, @NotNull ContentStatus status) {}
