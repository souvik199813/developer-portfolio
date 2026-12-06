package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record ProjectRequest(
    @PositiveOrZero Long version,
    @NotNull UUID profileId,
    @NotBlank @Size(max = 150) @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*") String slug,
    @NotBlank @Size(max = 250) String title,
    @NotBlank @Size(max = 100) String category,
    @NotBlank @Size(max = 20000) String shortDescription,
    @Size(max = 20000) String overview,
    UUID thumbnailId,
    @Size(max = 2048) String githubUrl,
    @Size(max = 2048) String demoUrl,
    LocalDate startDate,
    LocalDate endDate,
    @NotNull Boolean featured,
    @NotNull @Min(0) Integer displayOrder
) {}
