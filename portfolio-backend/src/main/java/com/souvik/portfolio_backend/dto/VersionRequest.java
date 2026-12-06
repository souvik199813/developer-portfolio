package com.souvik.portfolio_backend.dto;
import jakarta.validation.constraints.*;
public record VersionRequest(@NotNull @PositiveOrZero Long version) {}
