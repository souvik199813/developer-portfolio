package com.souvik.portfolio_backend.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.souvik.portfolio_backend.dto.EmailRequest;
import com.souvik.portfolio_backend.exception.EmailSendingException;
import com.souvik.portfolio_backend.service.EmailService;

@Service
public class EmailServiceImpl implements EmailService {

	private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

	private final RestClient client;
	private final boolean enabled;
	private final String senderName;
	private final String senderEmail;

	public EmailServiceImpl(@Qualifier("portfolioEmailRestClient") RestClient client,
			@Value("${portfolio.email.enabled:false}") boolean enabled,
			@Value("${portfolio.email.sender.name:Souvik Dutta - Developer Portfolio}") String senderName,
			@Value("${portfolio.email.sender.email:}") String senderEmail) {
		this.client = client;
		this.enabled = enabled;
		this.senderName = senderName.strip();
		this.senderEmail = senderEmail.strip();

		if (enabled && (!validHeader(this.senderName, 150) || !validEmail(this.senderEmail))) {
			throw new IllegalStateException("Valid email sender configuration is required");
		}
	}

	@Override
	public boolean isEnabled() {
		return enabled;
	}

	@Override
	public String sendHtmlEmail(EmailRequest request) {
		if (!enabled) {
			throw new EmailSendingException("Email sending is disabled");
		}
		validate(request);

		Map<String, String> recipient = new LinkedHashMap<>();
		recipient.put("email", request.recipientEmail().strip());
		if (hasText(request.recipientName())) {
			recipient.put("name", request.recipientName().strip());
		}

		Map<String, Object> body = new LinkedHashMap<>();
		body.put("sender", Map.of("name", senderName, "email", senderEmail));
		body.put("to", List.of(recipient));
		body.put("subject", request.subject().strip());
		body.put("htmlContent", request.htmlContent());
		body.put("replyTo",
				Map.of("email", hasText(request.replyToEmail()) ? request.replyToEmail().strip() : senderEmail));

		try {
			var response = client.post().uri("/v3/smtp/email").contentType(MediaType.APPLICATION_JSON).body(body)
					.retrieve().toEntity(BrevoResponse.class);

			BrevoResponse result = response.getBody();
			if (response.getStatusCode().value() != 201 || result == null || !hasText(result.messageId())) {
				log.warn("Email provider response did not confirm acceptance");
				throw new EmailSendingException("Email acceptance could not be confirmed");
			}
			log.info("Transactional email accepted by provider");
			return result.messageId();

		} catch (RestClientResponseException ex) {
			log.warn("Email provider rejected request: HTTP {}", ex.getStatusCode().value());
			throw new EmailSendingException("Email provider rejected the request");
		} catch (RestClientException ex) {
			log.warn("Email provider communication or response processing failed");
			throw new EmailSendingException("Email acceptance could not be confirmed");
		}
	}

	private static void validate(EmailRequest request) {
		if (request == null || !validEmail(request.recipientEmail()) || !validHeader(request.subject(), 200)
				|| !hasText(request.htmlContent()) || request.htmlContent().length() > 200_000
				|| (hasText(request.recipientName()) && !validHeader(request.recipientName(), 150))
				|| (hasText(request.replyToEmail()) && !validEmail(request.replyToEmail()))) {
			throw new IllegalArgumentException("Invalid email request");
		}
	}

	private static boolean hasText(String value) {
		return value != null && !value.isBlank();
	}

	private static boolean validHeader(String value, int maxLength) {
		return hasText(value) && value.length() <= maxLength && value.chars().noneMatch(Character::isISOControl);
	}

	private static boolean validEmail(String value) {
		return validHeader(value, 254) && value.strip().matches("[^\\s@<>]+@[^\\s@<>]+\\.[^\\s@<>]+");
	}

	public record BrevoResponse(String messageId) {
	}
}
