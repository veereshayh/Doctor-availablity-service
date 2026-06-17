package com.doctoravailability.patient;

import com.doctoravailability.patient.dto.PatientResponseDto;
import com.doctoravailability.patient.model.Patient;

public final class ApiMapper {

	private ApiMapper() {
	}

	public static PatientResponseDto toPatientResponse(Patient patient) {
		return new PatientResponseDto(
				patient.getId(),
				patient.getPatientName(),
				patient.getMobileNumber(),
				patient.getEmail(),
				patient.getCity(),
				patient.getPreferredNotificationType(),
				patient.isNotificationEnabled());
	}
}
