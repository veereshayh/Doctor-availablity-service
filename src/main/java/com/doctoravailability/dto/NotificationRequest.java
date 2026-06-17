package com.doctoravailability.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.doctoravailability.validation.LettersAndSpaces;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequest {

	@NotNull(message = "patientId is required")
	@Positive(message = "patientId must be a positive number")
	private Long patientId;

	@Positive(message = "doctorId must be a positive number")
	private Long doctorId;

	@Size(min = 2, max = 100, message = "hospitalName must be between 2 and 100 characters")
	@LettersAndSpaces(message = "hospitalName must contain only letters and spaces")
	private String hospitalName;

	@Size(min = 2, max = 100, message = "specilazation must be between 2 and 100 characters")
	@LettersAndSpaces(message = "specilazation must contain only letters and spaces")
	private String specilazation;

	@Size(min = 2, max = 100, message = "city must be between 2 and 100 characters")
	@LettersAndSpaces(message = "city must contain only letters and spaces")
	private String city;

	@NotNull(message = "availableDate is required")
	@FutureOrPresent(message = "availableDate must be today or in the future")
	private LocalDate availableDate;
}
