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
public class DoctorProxyController {

	private final GatewayProxyService gatewayProxyService;

	@Value("${services.doctor.url:http://localhost:8082}")
	private String doctorServiceUrl;

	public DoctorProxyController(GatewayProxyService gatewayProxyService) {
		this.gatewayProxyService = gatewayProxyService;
	}

	@GetMapping({ "/doctor/**", "/hospital/**" })
	public ResponseEntity<byte[]> get(HttpServletRequest request) {
		return forward(request, null);
	}

	@PostMapping({ "/doctor/**", "/hospital/**" })
	public ResponseEntity<byte[]> post(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	@PutMapping({ "/doctor/**", "/hospital/**" })
	public ResponseEntity<byte[]> put(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	@PatchMapping({ "/doctor/**", "/hospital/**" })
	public ResponseEntity<byte[]> patch(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	@DeleteMapping({ "/doctor/**", "/hospital/**" })
	public ResponseEntity<byte[]> delete(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	private ResponseEntity<byte[]> forward(HttpServletRequest request, byte[] body) {
		return gatewayProxyService.forward("doctor-service", doctorServiceUrl, request, body);
	}
}
