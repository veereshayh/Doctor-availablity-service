package com.doctoravailability.availability;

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
			"service", "availability-service",
			"status", "running",
			"owns", "doctor schedule, availability status and patient messages"
		);
	}
}
