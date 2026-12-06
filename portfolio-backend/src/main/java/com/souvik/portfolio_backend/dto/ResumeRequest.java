package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record ResumeRequest(
    @PositiveOrZero Long version,
    @NotNull UUID profileId,
    @NotBlank @Size(max = 200) String title,
    @NotBlank @Size(max = 100) String versionLabel,
    @NotNull UUID documentId,
    @Size(max = 20000) String description
) {}
