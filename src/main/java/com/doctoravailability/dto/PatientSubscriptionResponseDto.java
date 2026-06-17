package com.doctoravailability.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientSubscriptionResponseDto {

	private Long id;
	private Long patientId;
	private Long doctorId;
	private String doctorName;
	private String hospitalName;
	private String specilazation;
	private String city;
	private LocalDate requiredDate;
	private boolean active;
}
