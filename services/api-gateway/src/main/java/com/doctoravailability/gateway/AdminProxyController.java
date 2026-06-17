package com.doctoravailability.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/admin")
public class AdminProxyController {

	private final GatewayProxyService gatewayProxyService;

	@Value("${services.admin.url:http://localhost:8086}")
	private String adminServiceUrl;

	public AdminProxyController(GatewayProxyService gatewayProxyService) {
		this.gatewayProxyService = gatewayProxyService;
	}

	@GetMapping("/**")
	public ResponseEntity<byte[]> get(HttpServletRequest request) {
		return forward(request, null);
	}

	@PostMapping("/**")
	public ResponseEntity<byte[]> post(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	@PutMapping("/**")
	public ResponseEntity<byte[]> put(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	@PatchMapping("/**")
	public ResponseEntity<byte[]> patch(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	@DeleteMapping("/**")
	public ResponseEntity<byte[]> delete(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	private ResponseEntity<byte[]> forward(HttpServletRequest request, byte[] body) {
		return gatewayProxyService.forward("admin-service", adminServiceUrl, request, body);
	}
}
