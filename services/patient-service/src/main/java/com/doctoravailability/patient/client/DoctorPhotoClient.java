package com.doctoravailability.patient.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import io.github.resilience4j.retry.annotation.Retry;

@Component
public class DoctorPhotoClient {

	private final RestClient restClient;

	public DoctorPhotoClient(@Value("${services.doctor.url}") String doctorServiceUrl, RestClient.Builder restClientBuilder) {
		this.restClient = restClientBuilder.baseUrl(doctorServiceUrl).build();
	}

	@Retry(name = "patientSearchRead")
	public ResponseEntity<byte[]> loadDoctorPhoto(Long doctorId) {
		return restClient.get().uri("/doctor/{id}/photo", doctorId).accept(MediaType.ALL).retrieve().toEntity(byte[].class);
	}
}
