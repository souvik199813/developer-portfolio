package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record ExperienceAchievementRequest(
    @PositiveOrZero Long version,
    @NotNull UUID experienceId,
    @NotBlank @Size(max = 20000) String achievement,
    @NotNull @Min(0) Integer displayOrder
) {}
