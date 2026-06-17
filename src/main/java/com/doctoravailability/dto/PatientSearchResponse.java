package com.doctoravailability.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientSearchResponse {

	private boolean available;
	private String message;
	private DoctorAvailabilityResponseDto requestedDoctorAvailability;
	private List<DoctorRecommendationDto> recommendations;
}
