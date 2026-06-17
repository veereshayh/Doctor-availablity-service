package com.doctoravailability.admin.dto;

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
