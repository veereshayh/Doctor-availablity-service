package com.doctoravailability.notification.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "patient-service", url = "${services.patient.url:}")
public interface PatientServiceClient {

	@GetMapping("/patient/{id}")
	PatientContactDto findPatientById(@PathVariable Long id);
}
