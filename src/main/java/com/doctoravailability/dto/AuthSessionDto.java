package com.doctoravailability.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthSessionDto {

	private String accessToken;
	private String refreshToken;
	private String username;
	private String role;
	private Long doctorId;
	private Long patientId;
	private String profileDisplayName;
	private String profileSubtitle;
	private boolean doctorVerified;
	private String doctorVerificationStatus;

	public AuthResponse toAuthResponse() {
		return new AuthResponse(accessToken, username, role, doctorId, patientId, profileDisplayName, profileSubtitle,
				doctorVerified, doctorVerificationStatus);
	}
}
