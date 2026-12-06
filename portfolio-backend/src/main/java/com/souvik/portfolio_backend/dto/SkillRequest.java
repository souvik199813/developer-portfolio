package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record SkillRequest(
    @PositiveOrZero Long version,
    @NotNull UUID skillGroupId,
    @NotBlank @Size(max = 150) String name,
    KnowledgeLevel knowledgeLevel,
    @Size(max = 20000) String description,
    @NotNull Boolean featured,
    @NotNull @Min(0) Integer displayOrder
) {}
