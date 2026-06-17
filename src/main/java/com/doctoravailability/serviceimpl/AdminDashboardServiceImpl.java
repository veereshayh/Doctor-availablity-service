package com.doctoravailability.serviceimpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.doctoravailability.dto.AdminDashboardStatsDto;
import com.doctoravailability.dto.DoctorTodaySummaryDto;
import com.doctoravailability.model.Doctor;
import com.doctoravailability.model.DoctorAvailability;
import com.doctoravailability.repo.DoctorAvailabilityRepository;
import com.doctoravailability.repo.DoctorRepository;
import com.doctoravailability.repo.NotificationLogRepository;
import com.doctoravailability.service.AdminDashboardService;

@Service
public class AdminDashboardServiceImpl implements AdminDashboardService {

	private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("h:mm a");

	@Autowired
	private DoctorRepository doctorRepository;

	@Autowired
	private DoctorAvailabilityRepository doctorAvailabilityRepository;

	@Autowired
	private NotificationLogRepository notificationLogRepository;

	@Override
	public AdminDashboardStatsDto getDashboardStats() {
		LocalDate today = LocalDate.now();
		List<Doctor> doctors = doctorRepository.findAll();
		long doctorsCount = doctorRepository.count();
		List<DoctorAvailability> availableToday = doctorAvailabilityRepository
				.findByAvailableDateAndAvailabilityStatusIgnoreCase(today, "available");
		long todayAvailableDoctors = availableToday.stream().map(DoctorAvailability::getDoctorId).distinct().count();
		long todayUnavailableDoctors = Math.max(0, doctorsCount - todayAvailableDoctors);
		long patientAlertsSent = notificationLogRepository.countByNotificationStatusIgnoreCase("SENT");
		long patientAlertsSentToday = notificationLogRepository.countBySentAtBetween(today.atStartOfDay(),
				today.plusDays(1).atStartOfDay());
		List<DoctorTodaySummaryDto> availableDoctorsToday = buildAvailableDoctorSummaries(availableToday);
		Set<Long> availableDoctorIds = availableToday.stream()
				.map(DoctorAvailability::getDoctorId)
				.collect(Collectors.toSet());
		List<DoctorTodaySummaryDto> unavailableDoctorsToday = doctors.stream()
				.filter(doctor -> !availableDoctorIds.contains(doctor.getId()))
				.sorted(Comparator.comparing(Doctor::getDoctorName, String.CASE_INSENSITIVE_ORDER))
				.map(doctor -> new DoctorTodaySummaryDto(doctor.getId(), doctor.getDoctorName(), doctor.getHospitalName(),
						"No visiting hours shared today", ""))
				.toList();

		return new AdminDashboardStatsDto(today, doctorsCount, todayAvailableDoctors, todayUnavailableDoctors, 0,
				patientAlertsSent, patientAlertsSentToday, availableDoctorsToday, unavailableDoctorsToday);
	}

	private List<DoctorTodaySummaryDto> buildAvailableDoctorSummaries(List<DoctorAvailability> availabilityList) {
		return availabilityList.stream()
				.collect(Collectors.toMap(DoctorAvailability::getDoctorId, availability -> availability,
						(left, right) -> left.getStartTime().isBefore(right.getStartTime()) ? left : right))
				.values()
				.stream()
				.sorted(Comparator.comparing(DoctorAvailability::getDoctorName, String.CASE_INSENSITIVE_ORDER))
				.map(availability -> new DoctorTodaySummaryDto(availability.getDoctorId(), availability.getDoctorName(),
						availability.getHospitalName(), formatVisitingHours(availability),
						availability.getPatientMessage()))
				.toList();
	}

	private String formatVisitingHours(DoctorAvailability availability) {
		if (availability.getStartTime() == null || availability.getEndTime() == null) {
			return "Visiting hours not shared";
		}
		return availability.getStartTime().format(TIME_FORMATTER) + " - "
				+ availability.getEndTime().format(TIME_FORMATTER);
	}
}
