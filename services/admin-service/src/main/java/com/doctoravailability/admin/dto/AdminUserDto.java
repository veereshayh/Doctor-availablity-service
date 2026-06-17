package com.doctoravailability.admin.dto;

import java.time.LocalDateTime;

public record AdminUserDto(
		Long id,
		String username,
		String role,
		Long doctorId,
		Long patientId,
		boolean enabled,
		boolean doctorVerified,
		String doctorVerificationStatus,
		String doctorCertificateFileName,
		String doctorVerificationNotes,
		LocalDateTime doctorVerifiedAt,
		String doctorVerifiedBy) {
}
