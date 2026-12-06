package com.souvik.portfolio_backend.dto;
import jakarta.validation.constraints.*;
/** Only fixed route categories; no raw URLs, IPs, user agents or query strings. */
public record AnalyticsTrackRequest(@NotBlank @Pattern(regexp="/(|about|skills|experience|projects|education|certifications|achievements|blog|resume|contact)") String path) {}
