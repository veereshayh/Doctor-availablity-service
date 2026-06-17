package com.doctoravailability.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class AvailabilityProxyController {

	private final GatewayProxyService gatewayProxyService;

	@Value("${services.availability.url:http://localhost:8084}")
	private String availabilityServiceUrl;

	public AvailabilityProxyController(GatewayProxyService gatewayProxyService) {
		this.gatewayProxyService = gatewayProxyService;
	}

	@GetMapping({ "/doctoravailability/**", "/doctor-weekly-schedule/**", "/availability/**", "/appointments/**" })
	public ResponseEntity<byte[]> get(HttpServletRequest request) {
		return forward(request, null);
	}

	@PostMapping({ "/doctoravailability/**", "/doctor-weekly-schedule/**", "/availability/**", "/appointments/**" })
	public ResponseEntity<byte[]> post(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	@PutMapping({ "/doctoravailability/**", "/doctor-weekly-schedule/**", "/availability/**", "/appointments/**" })
	public ResponseEntity<byte[]> put(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	@PatchMapping({ "/doctoravailability/**", "/doctor-weekly-schedule/**", "/availability/**", "/appointments/**" })
	public ResponseEntity<byte[]> patch(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	@DeleteMapping({ "/doctoravailability/**", "/doctor-weekly-schedule/**", "/availability/**", "/appointments/**" })
	public ResponseEntity<byte[]> delete(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	private ResponseEntity<byte[]> forward(HttpServletRequest request, byte[] body) {
		return gatewayProxyService.forward("availability-service", availabilityServiceUrl, request, body);
	}
}
