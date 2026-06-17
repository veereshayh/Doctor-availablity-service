package com.doctoravailability.auth.dto;

public record AuthResponse(
	String token,
	String username,
	String role,
	Long doctorId,
	Long patientId,
	String profileDisplayName,
	String profileSubtitle,
	boolean doctorVerified,
	String doctorVerificationStatus
) {
}
