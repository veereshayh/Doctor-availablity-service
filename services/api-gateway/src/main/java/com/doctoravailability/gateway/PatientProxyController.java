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
public class PatientProxyController {

	private final GatewayProxyService gatewayProxyService;

	@Value("${services.patient.url:http://localhost:8083}")
	private String patientServiceUrl;

	public PatientProxyController(GatewayProxyService gatewayProxyService) {
		this.gatewayProxyService = gatewayProxyService;
	}

	@GetMapping({ "/patient/**" })
	public ResponseEntity<byte[]> get(HttpServletRequest request) {
		return forward(request, null);
	}

	@PostMapping({ "/patient/**" })
	public ResponseEntity<byte[]> post(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	@PutMapping({ "/patient/**" })
	public ResponseEntity<byte[]> put(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	@PatchMapping({ "/patient/**" })
	public ResponseEntity<byte[]> patch(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	@DeleteMapping({ "/patient/**" })
	public ResponseEntity<byte[]> delete(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	private ResponseEntity<byte[]> forward(HttpServletRequest request, byte[] body) {
		return gatewayProxyService.forward("patient-service", patientServiceUrl, request, body);
	}
}
