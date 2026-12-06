package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record EducationRequest(
    @PositiveOrZero Long version,
    @NotNull UUID profileId,
    @NotBlank @Size(max = 150) @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*") String slug,
    @NotBlank @Size(max = 200) String qualification,
    @NotBlank @Size(max = 250) String institution,
    @Size(max = 200) String specialization,
    @Size(max = 250) String boardOrUniversity,
    @Min(1900) @Max(2200) Short startYear,
    @Min(1900) @Max(2200) Short endYear,
    @Size(max = 100) String timelineLabel,
    @Size(max = 100) String grade,
    @Size(max = 200) String location,
    @Size(max = 20000) String description,
    @NotNull @Min(0) Integer displayOrder
) {}
