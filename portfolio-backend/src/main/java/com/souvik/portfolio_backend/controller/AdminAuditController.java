package com.souvik.portfolio_backend.controller;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.service.AuditReadService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/super/audit-logs")
public class AdminAuditController {
	private final AuditReadService service;

	public AdminAuditController(AuditReadService service) {
		this.service = service;
	}

	@GetMapping
	public ApiResponse<PageResponse<AuditLogResponse>> list(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return ApiResponse.ok("Audit logs retrieved", service.list(page, size));
	}
}
