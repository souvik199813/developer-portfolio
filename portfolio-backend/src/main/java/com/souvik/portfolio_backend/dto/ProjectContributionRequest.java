package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record ProjectContributionRequest(
    @PositiveOrZero Long version,
    @NotNull UUID projectId,
    @NotBlank @Size(max = 20000) String contribution,
    @NotNull @Min(0) Integer displayOrder
) {}
