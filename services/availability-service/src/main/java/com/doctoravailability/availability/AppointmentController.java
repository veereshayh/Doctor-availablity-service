package com.doctoravailability.availability;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.availability.dto.AppointmentBookingRequestDto;
import com.doctoravailability.availability.dto.AppointmentResponseDto;
import com.doctoravailability.availability.model.Appointment;
import com.doctoravailability.availability.repo.AppointmentRepository;
import com.doctoravailability.availability.service.AppointmentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

	private final AppointmentService appointmentService;
	private final AppointmentRepository appointmentRepository;

	public AppointmentController(AppointmentService appointmentService, AppointmentRepository appointmentRepository) {
		this.appointmentService = appointmentService;
		this.appointmentRepository = appointmentRepository;
	}

	@PostMapping("/book")
	@PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
	public ResponseEntity<AppointmentResponseDto> bookAppointment(
			@Valid @RequestBody AppointmentBookingRequestDto request) {
		return ResponseEntity.ok(toResponse(appointmentService.bookAppointment(request)));
	}

	@GetMapping("/{id}")
	@PostAuthorize("hasAnyRole('PATIENT','DOCTOR','ADMIN') or returnObject.body == null")
	public ResponseEntity<AppointmentResponseDto> findAppointmentById(@PathVariable Long id) {
		return ResponseEntity.of(appointmentRepository.findById(id).map(this::toResponse));
	}

	private AppointmentResponseDto toResponse(Appointment appointment) {
		return new AppointmentResponseDto(appointment.getId(), appointment.getPatientId(), appointment.getPatientName(),
				appointment.getDoctorId(), appointment.getAppointmentDate(), appointment.getStartTime(),
				appointment.getEndTime(), appointment.getAppointmentStatus(), appointment.getPatientMessage(),
				appointment.getCreatedAt());
	}
}
