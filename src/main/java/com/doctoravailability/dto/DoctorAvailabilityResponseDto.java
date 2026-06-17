package com.doctoravailability.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorAvailabilityResponseDto {

	private Long id;
	private Long doctorId;
	private String doctorName;
	private String specilazation;
	private String hospitalName;
	private String hospitalAddress;
	private String city;
	private String doctorPhotoUrl;
	private LocalDate availableDate;
	private LocalTime startTime;
	private LocalTime endTime;
	private String availabilityStatus;
	private String patientMessage;
	private LocalDateTime lastUpdatedTime;
	private String updatedBy;
}
