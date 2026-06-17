package com.doctoravailability.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.doctoravailability.validation.LettersAndSpaces;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthRegisterRequest {

	@NotBlank(message = "username is required")
	@Size(min = 3, max = 50, message = "username must be between 3 and 50 characters")
	private String username;

	@NotBlank(message = "password is required")
	@Size(min = 6, max = 100, message = "password must be between 6 and 100 characters")
	private String password;

	@NotBlank(message = "role is required")
	@Pattern(regexp = "^(?i)(DOCTOR|PATIENT|ADMIN)$", message = "role must be DOCTOR, PATIENT, or ADMIN")
	private String role;

	@Positive(message = "doctorId must be a positive number")
	private Long doctorId;

	@Positive(message = "patientId must be a positive number")
	private Long patientId;

	@Size(min = 2, max = 100, message = "doctorName must be between 2 and 100 characters")
	@LettersAndSpaces(message = "Doctor name should contain only letters and spaces")
	private String doctorName;

	@Size(min = 2, max = 100, message = "hospitalName must be between 2 and 100 characters")
	@LettersAndSpaces(message = "Hospital name should contain only letters and spaces")
	private String hospitalName;

	@Size(min = 2, max = 100, message = "patientName must be between 2 and 100 characters")
	@LettersAndSpaces(message = "Patient name should contain only letters and spaces")
	private String patientName;

	@Pattern(regexp = "^$|^[0-9]{10}$", message = "mobileNumber must be 10 digits")
	private String mobileNumber;

	@Email(message = "email must be valid")
	@Size(max = 254, message = "email must not exceed 254 characters")
	private String email;

	@Size(min = 2, max = 100, message = "city must be between 2 and 100 characters")
	@LettersAndSpaces(message = "City should contain only letters and spaces")
	private String city;

	@Pattern(regexp = "^$|^(?i)(SMS|EMAIL|PUSH)$", message = "preferredNotificationType must be SMS, EMAIL, or PUSH")
	private String preferredNotificationType;

	private Boolean notificationEnabled = true;
}
