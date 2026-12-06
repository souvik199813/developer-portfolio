package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record AchievementRequest(
    @PositiveOrZero Long version,
    @NotNull UUID profileId,
    @NotBlank @Size(max = 150) @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*") String slug,
    @NotBlank @Size(max = 250) String title,
    @Size(max = 200) String organization,
    LocalDate achievedOn,
    @Size(max = 20000) String description,
    AchievementCategory category,
    UUID attachmentId,
    @NotNull Boolean featured,
    @NotNull @Min(0) Integer displayOrder
) {}
