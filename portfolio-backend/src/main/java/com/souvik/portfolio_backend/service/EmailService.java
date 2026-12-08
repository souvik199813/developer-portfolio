package com.souvik.portfolio_backend.service;

import com.souvik.portfolio_backend.dto.EmailRequest;

public interface EmailService {

	boolean isEnabled();

	/** Returns the provider message ID on acceptance, not proof of delivery. */
	String sendHtmlEmail(EmailRequest request);
}
