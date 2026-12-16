package com.souvik.portfolio_backend.controller;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.service.ContactService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class ContactController {
	private final ContactService service;

	public ContactController(ContactService service) {
		this.service = service;
	}

	@PostMapping("/api/v1/public/portfolio/{profileId}/contact")
	public ResponseEntity<ApiResponse<Void>> submit(@PathVariable UUID profileId,
			@Valid @RequestBody ContactSubmitRequest r) {
		service.submit(profileId, r);
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Message received"));
	}

	@GetMapping("/api/v1/admin/contact-messages")
	public ApiResponse<PageResponse<ContactMessageResponse>> list(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return ApiResponse.ok("Messages retrieved", service.list(page, size));
	}

	@GetMapping("/api/v1/admin/contact-messages/{id}")
	public ApiResponse<ContactMessageResponse> get(@PathVariable UUID id) {
		return ApiResponse.ok("Message retrieved", service.get(id));
	}

	@PostMapping("/api/v1/admin/contact-messages/{id}/reply")
	public ApiResponse<ContactMessageResponse> reply(@PathVariable UUID id, @Valid @RequestBody ContactReplyRequest r) {
		return ApiResponse.ok("Reply accepted by email provider", service.reply(id, r));
	}

	@PatchMapping("/api/v1/admin/contact-messages/{id}")
	public ApiResponse<ContactMessageResponse> update(@PathVariable UUID id,
			@Valid @RequestBody ContactUpdateRequest r) {
		return ApiResponse.ok("Message updated", service.update(id, r));
	}
}
