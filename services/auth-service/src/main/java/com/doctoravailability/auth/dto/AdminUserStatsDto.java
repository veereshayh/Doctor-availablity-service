package com.doctoravailability.auth.dto;

public record AdminUserStatsDto(
		long totalUsers,
		long doctorsCount,
		long patientsCount,
		long adminsCount,
		long enabledUsers,
		long disabledUsers,
		long pendingDoctorVerifications,
		long approvedDoctorVerifications,
		long rejectedDoctorVerifications) {
}
