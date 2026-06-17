package com.doctoravailability.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorVerificationDecisionRequest {

	@Size(max = 500, message = "verificationNotes must not exceed 500 characters")
	private String verificationNotes;
}
