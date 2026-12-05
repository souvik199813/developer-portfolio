package com.souvik.portfolio_backend.dto;
import java.time.Instant;
public record TokenResponse(String tokenType, String accessToken, String refreshToken,
                            Instant accessExpiresAt, Instant refreshExpiresAt, AdminResponse user) {
    @Override public String toString() { return "TokenResponse[REDACTED]"; }
}
