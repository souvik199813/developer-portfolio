//package com.souvik.portfolio_backend.controller;
//
//import com.souvik.portfolio_backend.dto.*;
//import com.souvik.portfolio_backend.exception.ResourceNotFoundException;
//import com.souvik.portfolio_backend.service.PublishingService;
//import java.util.UUID;
//import org.springframework.http.*;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api/v1/public/portfolio")
//public class PublicPortfolioController {
//	private final PublishingService service;
//
//	public PublicPortfolioController(PublishingService service) {
//		this.service = service;
//	}
//
//	@GetMapping("/{profileId}")
//	public ResponseEntity<ApiResponse<PortfolioSnapshotResponse>> current(@PathVariable UUID profileId) {
//		return ResponseEntity.ok().cacheControl(CacheControl.noStore())
//				.body(ApiResponse.ok("Portfolio retrieved", service.current(profileId)));
//	}
//
//	@GetMapping("/{profileId}/sections/{section}")
//	public ResponseEntity<ApiResponse<Object>> section(@PathVariable UUID profileId, @PathVariable String section) {
//		var payload = service.current(profileId).payload();
//		if (!payload.containsKey(section))
//			throw new ResourceNotFoundException();
//		return ResponseEntity.ok().cacheControl(CacheControl.noStore())
//				.body(ApiResponse.ok("Section retrieved", payload.get(section)));
//	}
//}
package com.souvik.portfolio_backend.controller;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.exception.ResourceNotFoundException;
import com.souvik.portfolio_backend.service.PublicSnapshotCacheService;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/public/portfolio")
public class PublicPortfolioController {
	private final PublicSnapshotCacheService service;

	public PublicPortfolioController(PublicSnapshotCacheService service) {
		this.service = service;
	}

	@GetMapping("/{profileId}")
	public ResponseEntity<ApiResponse<PortfolioSnapshotResponse>> current(@PathVariable UUID profileId) {
		return ResponseEntity.ok().cacheControl(CacheControl.noStore())
				.body(ApiResponse.ok("Portfolio retrieved", service.current(profileId)));
	}

	@GetMapping("/{profileId}/sections/{section}")
	public ResponseEntity<ApiResponse<Object>> section(@PathVariable UUID profileId, @PathVariable String section) {
		var payload = service.current(profileId).payload();
		if (!payload.containsKey(section))
			throw new ResourceNotFoundException();
		return ResponseEntity.ok().cacheControl(CacheControl.noStore())
				.body(ApiResponse.ok("Section retrieved", payload.get(section)));
	}
}
