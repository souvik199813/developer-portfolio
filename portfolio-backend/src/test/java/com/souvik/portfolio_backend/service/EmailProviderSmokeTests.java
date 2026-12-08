package com.souvik.portfolio_backend.service;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import com.souvik.portfolio_backend.config.EmailConfig;
import com.souvik.portfolio_backend.dto.EmailRequest;
import com.souvik.portfolio_backend.service.impl.EmailServiceImpl;

@SpringJUnitConfig({EmailConfig.class, EmailServiceImpl.class})
@TestPropertySource(properties = {
    "portfolio.email.enabled=true",
    "portfolio.email.sender.name=${PORTFOLIO_EMAIL_SENDER_NAME:Souvik Dutta - Developer Portfolio}",
    "portfolio.email.sender.email=${PORTFOLIO_EMAIL_SENDER_ADDRESS:}",
    "portfolio.email.brevo.api-key=${BREVO_API_KEY:}"
})
@EnabledIfEnvironmentVariable(named = "PORTFOLIO_EMAIL_SMOKE_TEST", matches = "true")
class EmailProviderSmokeTests {

    @Autowired
    private EmailService emailService;

    @Value("${PORTFOLIO_EMAIL_SMOKE_TO:}")
    private String recipient;

    @Test
    void sendsOneExplicitlyRequestedSmokeEmail() {
        assertFalse(recipient.isBlank(), "Set PORTFOLIO_EMAIL_SMOKE_TO to your own email");
        String messageId = emailService.sendHtmlEmail(new EmailRequest(
                recipient, null, "Portfolio - Spring Boot Email Smoke Test",
                "<h2>Spring Boot email integration</h2><p>This is a deliberately requested test email.</p>",
                null));
        assertFalse(messageId.isBlank());
    }
}
