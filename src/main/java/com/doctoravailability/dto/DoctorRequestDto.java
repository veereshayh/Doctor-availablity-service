package com.doctoravailability.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.doctoravailability.validation.LettersAndSpaces;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorRequestDto {

	@NotBlank(message = "doctorName is required")
	@Size(min = 2, max = 100, message = "doctorName must be between 2 and 100 characters")
	@LettersAndSpaces(message = "doctorName must contain only letters and spaces")
	private String doctorName;

	@NotBlank(message = "specilazation is required")
	@Size(min = 2, max = 100, message = "specilazation must be between 2 and 100 characters")
	@LettersAndSpaces(message = "specilazation must contain only letters and spaces")
	private String specilazation;

	@Size(min = 2, max = 100, message = "hospitalName must be between 2 and 100 characters")
	@LettersAndSpaces(message = "hospitalName must contain only letters and spaces")
	private String hospitalName;

	@Size(min = 2, max = 100, message = "city must be between 2 and 100 characters")
	@LettersAndSpaces(message = "city must contain only letters and spaces")
	private String city;

	@Positive(message = "hospitalId must be a positive number")
	private Long hospitalId;

	@AssertTrue(message = "Either hospitalId or both hospitalName and city are required")
	public boolean isHospitalReferenceValid() {
		if (hospitalId != null) {
			return true;
		}
		return hospitalName != null && !hospitalName.isBlank() && city != null && !city.isBlank();
	}
}
