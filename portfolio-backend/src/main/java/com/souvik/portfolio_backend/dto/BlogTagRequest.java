package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record BlogTagRequest(
    @PositiveOrZero Long version,
    @NotNull UUID blogPostId,
    @NotBlank @Size(max = 100) String tagName,
    @NotBlank @Size(max = 150) @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*") String tagSlug,
    @NotNull @Min(0) Integer displayOrder
) {}
