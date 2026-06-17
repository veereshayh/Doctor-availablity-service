package com.doctoravailability.dto;

import com.doctoravailability.validation.LettersAndSpaces;
import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HospitalRequestDto {

	@JsonAlias("HospitalName")
	@NotBlank(message = "hospitalName is required")
	@Size(min = 2, max = 100, message = "hospitalName must be between 2 and 100 characters")
	@LettersAndSpaces(message = "Hospital name should contain only letters and spaces")
	private String hospitalName;

	@JsonAlias("Address")
	@NotBlank(message = "address is required")
	@Size(min = 5, max = 255, message = "address must be between 5 and 255 characters")
	private String address;

	@JsonAlias("City")
	@NotBlank(message = "city is required")
	@Size(min = 2, max = 100, message = "city must be between 2 and 100 characters")
	@LettersAndSpaces(message = "City should contain only letters and spaces")
	private String city;
}
