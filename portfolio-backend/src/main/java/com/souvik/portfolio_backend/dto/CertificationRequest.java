package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record CertificationRequest(
    @PositiveOrZero Long version,
    @NotNull UUID profileId,
    @NotBlank @Size(max = 150) @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*") String slug,
    @NotBlank @Size(max = 250) String title,
    @NotBlank @Size(max = 200) String issuer,
    LocalDate issuedOn,
    LocalDate expiresOn,
    @Size(max = 100) String completionLabel,
    @Size(max = 200) String credentialId,
    @Size(max = 2048) String verificationUrl,
    UUID imageId,
    UUID documentId,
    @NotNull Boolean featured,
    @NotNull @Min(0) Integer displayOrder
) {}
