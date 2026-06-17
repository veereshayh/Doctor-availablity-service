package com.doctoravailability.patient.dto;

import java.util.List;

public record PatientSearchResponse(
		boolean available,
		String message,
		DoctorAvailabilityResponseDto requestedDoctorAvailability,
		List<DoctorRecommendationDto> recommendations) {
}
