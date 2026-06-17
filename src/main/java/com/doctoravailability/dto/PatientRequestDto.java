package com.doctoravailability.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.doctoravailability.validation.LettersAndSpaces;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientRequestDto {

	@NotBlank(message = "patientName is required")
	@Size(min = 2, max = 100, message = "patientName must be between 2 and 100 characters")
	@LettersAndSpaces(message = "Patient name should contain only letters and spaces")
	private String patientName;

	@NotBlank(message = "mobileNumber is required")
	@Pattern(regexp = "^[0-9]{10}$", message = "mobileNumber must be 10 digits")
	private String mobileNumber;

	@NotBlank(message = "email is required")
	@Email(message = "email must be valid")
	@Size(max = 254, message = "email must not exceed 254 characters")
	private String email;

	@NotBlank(message = "city is required")
	@Size(min = 2, max = 100, message = "city must be between 2 and 100 characters")
	@LettersAndSpaces(message = "City should contain only letters and spaces")
	private String city;

	@NotBlank(message = "preferredNotificationType is required")
	@Pattern(regexp = "^(?i)(SMS|EMAIL|PUSH)$", message = "preferredNotificationType must be SMS, EMAIL, or PUSH")
	private String preferredNotificationType;

	private boolean notificationEnabled;
}
