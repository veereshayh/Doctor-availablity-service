package com.doctoravailability.availability;

import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.availability.dto.AdminAvailabilityStatsDto;
import com.doctoravailability.availability.repo.DoctorAvailabilityRepository;
import com.doctoravailability.availability.repo.DoctorWeeklyScheduleRepository;

@RestController
@RequestMapping("/internal/admin/availability")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAvailabilityController {

	private final DoctorAvailabilityRepository doctorAvailabilityRepository;
	private final DoctorWeeklyScheduleRepository doctorWeeklyScheduleRepository;

	public AdminAvailabilityController(DoctorAvailabilityRepository doctorAvailabilityRepository,
			DoctorWeeklyScheduleRepository doctorWeeklyScheduleRepository) {
		this.doctorAvailabilityRepository = doctorAvailabilityRepository;
		this.doctorWeeklyScheduleRepository = doctorWeeklyScheduleRepository;
	}

	@GetMapping("/stats")
	public ResponseEntity<AdminAvailabilityStatsDto> getAvailabilityStats() {
		LocalDate today = LocalDate.now();
		long todayAvailabilityEntries = doctorAvailabilityRepository.countByAvailableDate(today);
		long todayAvailableEntries = doctorAvailabilityRepository
				.countByAvailableDateAndAvailabilityStatusIgnoreCase(today, "available");
		long todayUnavailableEntries = doctorAvailabilityRepository
				.countByAvailableDateAndAvailabilityStatusIgnoreCase(today, "unavailable");
		return ResponseEntity.ok(new AdminAvailabilityStatsDto(today, doctorAvailabilityRepository.count(),
				todayAvailabilityEntries, todayAvailableEntries, todayUnavailableEntries,
				doctorWeeklyScheduleRepository.count()));
	}
}
