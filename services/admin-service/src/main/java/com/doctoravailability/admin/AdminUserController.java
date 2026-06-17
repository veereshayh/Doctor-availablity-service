package com.doctoravailability.admin;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.admin.dto.AdminUserDto;
import com.doctoravailability.admin.dto.AdminUserPageDto;
import com.doctoravailability.admin.dto.UserEnabledRequest;
import com.doctoravailability.admin.service.AdminOrchestrationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

	private final AdminOrchestrationService adminService;

	public AdminUserController(AdminOrchestrationService adminService) {
		this.adminService = adminService;
	}

	@GetMapping
	public ResponseEntity<AdminUserPageDto> findUsers(@RequestParam(required = false) String role,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
		return ResponseEntity.ok(adminService.findUsers(role, page, size));
	}

	@PatchMapping("/{id}/enabled")
	public ResponseEntity<AdminUserDto> updateUserEnabled(@PathVariable Long id,
			@Valid @RequestBody UserEnabledRequest request) {
		return ResponseEntity.ok(adminService.updateUserEnabled(id, request));
	}
}
