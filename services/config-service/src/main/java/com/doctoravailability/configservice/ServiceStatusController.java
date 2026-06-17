package com.doctoravailability.configservice;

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
			"service", "config-service",
			"status", "running",
			"owns", "shared externalized configuration for microservices"
		);
	}
}
