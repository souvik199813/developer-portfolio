package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record ExperienceRequest(
    @PositiveOrZero Long version,
    @NotNull UUID profileId,
    @NotBlank @Size(max = 150) @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*") String slug,
    @NotBlank @Size(max = 200) String companyName,
    @NotBlank @Size(max = 200) String jobTitle,
    UUID companyLogoId,
    EmploymentType employmentType,
    @Size(max = 200) String location,
    LocalDate startDate,
    LocalDate endDate,
    @NotNull Boolean isCurrent,
    @Size(max = 100) String timelineLabel,
    @Size(max = 20000) String description,
    @NotNull @Min(0) Integer displayOrder
) {}
