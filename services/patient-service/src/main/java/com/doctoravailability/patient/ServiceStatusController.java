package com.doctoravailability.patient;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal")
public class ServiceStatusController {

	@GetMapping("/status")
	public Map<String, String> status() {
		return Map.of(
			"service", "patient-service",
			"status", "running",
			"owns", "patient profile and patient-facing search flow"
		);
	}
}
