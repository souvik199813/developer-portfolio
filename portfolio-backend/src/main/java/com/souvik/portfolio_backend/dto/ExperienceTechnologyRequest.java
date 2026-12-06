package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record ExperienceTechnologyRequest(
    @PositiveOrZero Long version,
    @NotNull UUID experienceId,
    @NotBlank @Size(max = 150) String technologyName,
    @NotNull @Min(0) Integer displayOrder
) {}
