package com.doctoravailability.doctor;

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
			"service", "doctor-service",
			"status", "running",
			"owns", "doctor profile, certificates, photos, verification and hospital list"
		);
	}
}
