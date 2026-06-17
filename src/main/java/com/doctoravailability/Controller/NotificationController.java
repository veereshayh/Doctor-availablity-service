package com.doctoravailability.Controller;

import java.util.List;
import java.time.LocalDate;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.dto.PagedResponseDto;
import com.doctoravailability.dto.NotificationRequest;
import com.doctoravailability.dto.NotificationLogResponseDto;
import com.doctoravailability.dto.NotificationResponse;
import com.doctoravailability.mapper.ApiMapper;
import com.doctoravailability.model.NotificationLog;
import com.doctoravailability.service.NotificationService;
import com.doctoravailability.util.PaginationUtils;

@RestController
@RequestMapping("/notification")
public class NotificationController {

	@Autowired
	private NotificationService notificationService;

	@PostMapping("/send")
	public ResponseEntity<NotificationResponse> sendAvailabilityNotification(
			@Valid @RequestBody NotificationRequest notificationRequest) {
		NotificationResponse response = notificationService.sendAvailabilityNotification(notificationRequest);
		return ResponseEntity.ok(response);
	}

	@GetMapping("/")
	public ResponseEntity<PagedResponseDto<NotificationLogResponseDto>> findAllNotifications(
			@RequestParam(required = false) String notificationType,
			@RequestParam(required = false) String notificationStatus,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size,
			@RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String sortDir) {
		Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, sortDir);
		Page<NotificationLog> notifications = notificationService.findAllNotifications(notificationType, notificationStatus,
				fromDate, toDate, pageable);
		return ResponseEntity.ok(
				PaginationUtils.toPagedResponse(notifications, ApiMapper::toNotificationLogResponse, sortBy, sortDir));
	}

	@GetMapping("/patient/{patientId}")
	public ResponseEntity<PagedResponseDto<NotificationLogResponseDto>> findNotificationsByPatientId(
			@PathVariable Long patientId,
			@RequestParam(required = false) String notificationType,
			@RequestParam(required = false) String notificationStatus,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size,
			@RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String sortDir) {
		Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, sortDir);
		Page<NotificationLog> notifications = notificationService.findNotificationsByPatientId(patientId,
				notificationType, notificationStatus, fromDate, toDate, pageable);
		return ResponseEntity.ok(
				PaginationUtils.toPagedResponse(notifications, ApiMapper::toNotificationLogResponse, sortBy, sortDir));
	}

	@PatchMapping("/{id}/read")
	public ResponseEntity<NotificationLogResponseDto> markNotificationAsRead(@PathVariable Long id) {
		return ResponseEntity.ok(ApiMapper.toNotificationLogResponse(notificationService.markNotificationAsRead(id)));
	}
}
