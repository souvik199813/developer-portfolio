package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record ProjectMediaRequest(
    @PositiveOrZero Long version,
    @NotNull UUID projectId,
    @NotNull UUID mediaAssetId,
    @Size(max = 500) String caption,
    @NotNull @Min(0) Integer displayOrder
) {}
