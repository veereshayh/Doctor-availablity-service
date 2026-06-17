package com.doctoravailability.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.doctoravailability.validation.LettersAndSpaces;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorAvailabilityRequestDto {

	private Long doctorId;

	@Size(min = 2, max = 100, message = "doctorName must be between 2 and 100 characters")
	@LettersAndSpaces(message = "doctorName must contain only letters and spaces")
	private String doctorName;

	@Size(min = 2, max = 100, message = "specilazation must be between 2 and 100 characters")
	@LettersAndSpaces(message = "specilazation must contain only letters and spaces")
	private String specilazation;

	@Size(min = 2, max = 100, message = "hospitalName must be between 2 and 100 characters")
	@LettersAndSpaces(message = "hospitalName must contain only letters and spaces")
	private String hospitalName;

	@NotNull(message = "availableDate is required")
	@FutureOrPresent(message = "availableDate must be today or in the future")
	private LocalDate availableDate;

	@NotNull(message = "startTime is required")
	private LocalTime startTime;

	@NotNull(message = "endTime is required")
	private LocalTime endTime;

	@LettersAndSpaces(message = "availabilityStatus must contain only letters and spaces")
	private String availabilityStatus;

	@Size(max = 500, message = "patientMessage must not exceed 500 characters")
	private String patientMessage;

	@Size(min = 2, max = 100, message = "updatedBy must be between 2 and 100 characters")
	@LettersAndSpaces(message = "updatedBy must contain only letters and spaces")
	private String updatedBy;

	@AssertTrue(message = "endTime must be after startTime")
	public boolean isValidTimeRange() {
		if (startTime == null || endTime == null) {
			return true;
		}
		return endTime.isAfter(startTime);
	}
}
