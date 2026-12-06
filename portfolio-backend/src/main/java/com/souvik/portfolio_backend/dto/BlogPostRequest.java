package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record BlogPostRequest(
    @PositiveOrZero Long version,
    @NotNull UUID profileId,
    @NotBlank @Size(max = 150) @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*") String slug,
    @NotBlank @Size(max = 250) String title,
    @NotBlank @Size(max = 100) String category,
    @Size(max = 20000) String summary,
    @NotBlank @Size(max = 100000) String bodyMarkdown,
    UUID coverImageId,
    @Size(max = 250) String seoTitle,
    @Size(max = 500) String metaDescription,
    @NotNull Boolean featured,
    @NotNull @Min(0) Integer displayOrder
) {}
