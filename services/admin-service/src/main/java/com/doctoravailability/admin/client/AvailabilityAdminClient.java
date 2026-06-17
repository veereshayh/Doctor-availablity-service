package com.doctoravailability.admin.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.doctoravailability.admin.dto.AdminAvailabilityStatsDto;

@FeignClient(name = "availability-service")
public interface AvailabilityAdminClient {

	@GetMapping("/internal/admin/availability/stats")
	AdminAvailabilityStatsDto getAvailabilityStats();
}
