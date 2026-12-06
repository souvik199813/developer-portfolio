package com.souvik.portfolio_backend.controller;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.service.AnalyticsService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

@RestController
public class AnalyticsController {
	private final AnalyticsService service;

	public AnalyticsController(AnalyticsService service) {
		this.service = service;
	}

	@PostMapping("/api/v1/public/portfolio/{profileId}/analytics")
	public ApiResponse<Void> track(@PathVariable UUID profileId, @Valid @RequestBody AnalyticsTrackRequest r) {
		service.track(profileId, r);
		return ApiResponse.ok("Event recorded");
	}

	@GetMapping("/api/v1/admin/analytics/{profileId}")
	public ApiResponse<List<AnalyticsDailyResponse>> report(@PathVariable UUID profileId,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
		return ApiResponse.ok("Analytics retrieved", service.report(profileId, from, to));
	}
}
