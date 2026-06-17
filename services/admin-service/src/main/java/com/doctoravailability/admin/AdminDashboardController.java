package com.doctoravailability.admin;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.admin.dto.AdminDashboardStatsDto;
import com.doctoravailability.admin.service.AdminOrchestrationService;

@RestController
@RequestMapping("/admin/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

	private final AdminOrchestrationService adminService;

	public AdminDashboardController(AdminOrchestrationService adminService) {
		this.adminService = adminService;
	}

	@GetMapping("/stats")
	public ResponseEntity<AdminDashboardStatsDto> getDashboardStats() {
		return ResponseEntity.ok(adminService.getDashboardStats());
	}
}
