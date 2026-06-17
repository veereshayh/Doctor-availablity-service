package com.doctoravailability.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

	private String token;
	private String username;
	private String role;
	private Long doctorId;
	private Long patientId;
	private String profileDisplayName;
	private String profileSubtitle;
	private boolean doctorVerified;
	private String doctorVerificationStatus;
}
