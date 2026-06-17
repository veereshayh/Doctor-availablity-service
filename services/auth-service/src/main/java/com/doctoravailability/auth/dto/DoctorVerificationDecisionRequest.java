package com.doctoravailability.auth.dto;

import jakarta.validation.constraints.Size;

public record DoctorVerificationDecisionRequest(
		@Size(max = 500, message = "verificationNotes must not exceed 500 characters")
		String verificationNotes) {
}
