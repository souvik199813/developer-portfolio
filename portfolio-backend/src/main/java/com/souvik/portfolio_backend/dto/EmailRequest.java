package com.souvik.portfolio_backend.dto;

/** Internal service DTO, not a public API request. HTML must be generated safely. */
public record EmailRequest(
        String recipientEmail,
        String recipientName,
        String subject,
        String htmlContent,
        String replyToEmail) {
}
