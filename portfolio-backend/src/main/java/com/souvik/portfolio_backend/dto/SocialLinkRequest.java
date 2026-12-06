package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record SocialLinkRequest(
    @PositiveOrZero Long version,
    @NotNull UUID profileId,
    @NotBlank @Size(max = 50) @Pattern(regexp = "[a-z0-9]+([_-][a-z0-9]+)*") String platform,
    @NotBlank @Size(max = 100) String label,
    @NotBlank @Size(max = 2048) String url,
    @Size(max = 100) String iconName,
    @NotNull @Min(0) Integer displayOrder,
    @NotNull Boolean isVisible
) {}
