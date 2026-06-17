package com.doctoravailability.auth.dto;

public record AuthSessionDto(
	String accessToken,
	String refreshToken,
	String username,
	String role,
	Long doctorId,
	Long patientId,
	String profileDisplayName,
	String profileSubtitle,
	boolean doctorVerified,
	String doctorVerificationStatus
) {
	public AuthResponse toAuthResponse() {
		return new AuthResponse(accessToken, username, role, doctorId, patientId, profileDisplayName, profileSubtitle,
				doctorVerified, doctorVerificationStatus);
	}
}
