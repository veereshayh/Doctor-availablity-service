package com.doctoravailability.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorTodaySummaryDto {

	private Long doctorId;
	private String doctorName;
	private String hospitalName;
	private String visitingHours;
	private String patientMessage;
}
