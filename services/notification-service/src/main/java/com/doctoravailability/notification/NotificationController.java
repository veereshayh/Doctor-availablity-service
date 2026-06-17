package com.doctoravailability.notification;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.notification.dto.AvailabilityPublishedEvent;
import com.doctoravailability.notification.dto.NotificationLogResponseDto;
import com.doctoravailability.notification.dto.PagedResponseDto;
import com.doctoravailability.notification.dto.PublishNotificationResponse;
import com.doctoravailability.notification.model.NotificationLog;
import com.doctoravailability.notification.service.NotificationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping({ "/notifications", "/notification" })
public class NotificationController {

	private final NotificationService notificationService;

	public NotificationController(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@PostMapping("/availability")
	@PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
	public ResponseEntity<PublishNotificationResponse> publishAvailabilityUpdate(
			@Valid @RequestBody AvailabilityPublishedEvent event) {
		return ResponseEntity.ok(notificationService.publishAvailabilityUpdate(event));
	}

	@GetMapping("/patient/{patientId}")
	@PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
	public ResponseEntity<PagedResponseDto<NotificationLogResponseDto>> findNotificationsByPatient(
			@PathVariable Long patientId,
			@RequestParam(required = false) String notificationType,
			@RequestParam(required = false) String notificationStatus,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
			@RequestParam(required = false) Boolean unread,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size,
			@RequestParam(defaultValue = "sentAt") String sortBy,
			@RequestParam(defaultValue = "desc") String sortDir) {
		Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, sortDir);
		Page<NotificationLog> notifications = notificationService.findNotificationsByPatient(patientId,
				notificationType, notificationStatus, fromDate, toDate, unread, pageable);
		return ResponseEntity.ok(PaginationUtils.toPagedResponse(notifications, NotificationApiMapper::toResponse,
				sortBy, sortDir));
	}

	@GetMapping("/patient/{patientId}/unread-count")
	@PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
	public ResponseEntity<Map<String, Long>> countUnread(@PathVariable Long patientId) {
		return ResponseEntity.ok(Map.of("unreadCount", notificationService.countUnread(patientId)));
	}

	@PatchMapping("/{id}/read")
	@PostAuthorize("hasAnyRole('PATIENT','ADMIN') or returnObject.body == null")
	public ResponseEntity<NotificationLogResponseDto> markNotificationAsRead(@PathVariable Long id) {
		return ResponseEntity.ok(NotificationApiMapper.toResponse(notificationService.markNotificationAsRead(id)));
	}
}
