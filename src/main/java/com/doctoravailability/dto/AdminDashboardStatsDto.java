package com.doctoravailability.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardStatsDto {

	private LocalDate summaryDate;
	private long doctorsCount;
	private long todayAvailableDoctors;
	private long todayUnavailableDoctors;
	private long pendingBookings;
	private long patientAlertsSent;
	private long patientAlertsSentToday;
	private List<DoctorTodaySummaryDto> availableDoctorsToday;
	private List<DoctorTodaySummaryDto> unavailableDoctorsToday;
}
