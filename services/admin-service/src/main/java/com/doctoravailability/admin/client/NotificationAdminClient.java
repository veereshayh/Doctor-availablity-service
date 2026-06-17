package com.doctoravailability.admin.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.doctoravailability.admin.dto.AdminNotificationStatsDto;

@FeignClient(name = "notification-service")
public interface NotificationAdminClient {

	@GetMapping("/internal/admin/notifications/stats")
	AdminNotificationStatsDto getNotificationStats();
}
