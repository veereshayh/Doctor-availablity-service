package com.doctoravailability.availability;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.availability.dto.DoctorWeeklyScheduleRequestDto;
import com.doctoravailability.availability.dto.DoctorWeeklyScheduleResponseDto;
import com.doctoravailability.availability.service.DoctorWeeklyScheduleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/doctor-weekly-schedule")
public class DoctorWeeklyScheduleController {

	private final DoctorWeeklyScheduleService doctorWeeklyScheduleService;

	public DoctorWeeklyScheduleController(DoctorWeeklyScheduleService doctorWeeklyScheduleService) {
		this.doctorWeeklyScheduleService = doctorWeeklyScheduleService;
	}

	@GetMapping("/")
	@PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
	public ResponseEntity<List<DoctorWeeklyScheduleResponseDto>> findMyWeeklySchedule(@RequestParam Long doctorId) {
		return ResponseEntity.ok(doctorWeeklyScheduleService.findMyWeeklySchedule(doctorId).stream()
				.map(AvailabilityApiMapper::toResponse).toList());
	}

	@PostMapping("/")
	@PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
	public ResponseEntity<DoctorWeeklyScheduleResponseDto> saveMyWeeklySchedule(
			@Valid @RequestBody DoctorWeeklyScheduleRequestDto requestDto) {
		return ResponseEntity.ok(AvailabilityApiMapper.toResponse(doctorWeeklyScheduleService.saveMyWeeklySchedule(requestDto)));
	}
}
