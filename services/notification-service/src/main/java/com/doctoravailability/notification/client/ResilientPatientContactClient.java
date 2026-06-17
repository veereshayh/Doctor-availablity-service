package com.doctoravailability.notification.client;

import org.springframework.stereotype.Component;

import io.github.resilience4j.retry.annotation.Retry;

/** Retrieves patient contact details with a short transient-failure retry. */
@Component
public class ResilientPatientContactClient {

	private final PatientServiceClient patientServiceClient;

	public ResilientPatientContactClient(PatientServiceClient patientServiceClient) {
		this.patientServiceClient = patientServiceClient;
	}

	@Retry(name = "patientContactRead")
	public PatientContactDto findPatientById(Long patientId) {
		return patientServiceClient.findPatientById(patientId);
	}
}
