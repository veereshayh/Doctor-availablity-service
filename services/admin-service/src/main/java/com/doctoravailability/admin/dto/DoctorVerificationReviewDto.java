package com.doctoravailability.admin.dto;

import java.time.LocalDateTime;

public record DoctorVerificationReviewDto(
		Long authUserId,
		Long doctorId,
		String username,
		String doctorName,
		String hospitalName,
		String city,
		String verificationStatus,
		boolean doctorVerified,
		String certificateFileName,
		String verificationNotes,
		LocalDateTime verifiedAt,
		String verifiedBy) {
}
