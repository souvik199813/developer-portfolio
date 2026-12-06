package com.souvik.portfolio_backend.controller;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.service.PublishingService;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/publishing")
public class AdminPublishingController {
	private final PublishingService service;

	public AdminPublishingController(PublishingService service) {
		this.service = service;
	}

	@PostMapping("/{profileId}/publish")
	public ApiResponse<PortfolioSnapshotResponse> publish(@PathVariable UUID profileId) {
		return ApiResponse.ok("Snapshot published", service.publish(profileId));
	}

	@PostMapping("/{profileId}/unpublish")
	public ApiResponse<Void> unpublish(@PathVariable UUID profileId) {
		service.unpublish(profileId);
		return ApiResponse.ok("Snapshot unpublished");
	}

	@GetMapping("/{profileId}/current")
	public ApiResponse<PortfolioSnapshotResponse> current(@PathVariable UUID profileId) {
		return ApiResponse.ok("Snapshot retrieved", service.current(profileId));
	}
}
