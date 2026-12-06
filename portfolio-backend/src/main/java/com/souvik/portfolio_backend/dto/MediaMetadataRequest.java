package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import jakarta.validation.constraints.*;
public record MediaMetadataRequest(@NotNull @PositiveOrZero Long version,@Size(max=500) String altText,@Size(max=2000) String description,@NotNull MediaVisibility visibility,@NotNull MediaStatus status) {}
