package com.doctoravailability.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientResponseDto {

	private Long id;
	private String patientName;
	private String mobileNumber;
	private String email;
	private String city;
	private String preferredNotificationType;
	private boolean notificationEnabled;
}
