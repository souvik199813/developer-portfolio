package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record ProfileLanguageRequest(
    @PositiveOrZero Long version,
    @NotNull UUID profileId,
    @NotBlank @Size(max = 35) @Pattern(regexp = "[a-z]{2,8}(-[a-z0-9]{1,8})*") String languageCode,
    @NotBlank @Size(max = 100) String languageName,
    @NotNull LanguageProficiency proficiency,
    @NotNull @Min(0) Integer displayOrder,
    @NotNull Boolean isVisible
) {}
