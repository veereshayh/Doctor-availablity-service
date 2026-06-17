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
public class NotificationProxyController {

	private final GatewayProxyService gatewayProxyService;

	@Value("${services.notification.url:http://localhost:8085}")
	private String notificationServiceUrl;

	public NotificationProxyController(GatewayProxyService gatewayProxyService) {
		this.gatewayProxyService = gatewayProxyService;
	}

	@GetMapping({
			"/subscription", "/subscription/", "/subscription/**",
			"/notifications", "/notifications/", "/notifications/**",
			"/notification", "/notification/", "/notification/**" })
	public ResponseEntity<byte[]> get(HttpServletRequest request) {
		return forward(request, null);
	}

	@PostMapping({
			"/subscription", "/subscription/", "/subscription/**",
			"/notifications", "/notifications/", "/notifications/**",
			"/notification", "/notification/", "/notification/**" })
	public ResponseEntity<byte[]> post(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	@PutMapping({
			"/subscription", "/subscription/", "/subscription/**",
			"/notifications", "/notifications/", "/notifications/**",
			"/notification", "/notification/", "/notification/**" })
	public ResponseEntity<byte[]> put(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	@PatchMapping({
			"/subscription", "/subscription/", "/subscription/**",
			"/notifications", "/notifications/", "/notifications/**",
			"/notification", "/notification/", "/notification/**" })
	public ResponseEntity<byte[]> patch(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
		return forward(request, body);
	}

	@DeleteMapping({
			"/subscription", "/subscription/", "/subscription/**",
			"/notifications", "/notifications/", "/notifications/**",
			"/notification", "/notification/", "/notification/**" })
	public ResponseEntity<byte[]> delete(HttpServletRequest request) {
		return forward(request, null);
	}

	private ResponseEntity<byte[]> forward(HttpServletRequest request, byte[] body) {
		return gatewayProxyService.forward("notification-service", notificationServiceUrl, request, body);
	}
}
