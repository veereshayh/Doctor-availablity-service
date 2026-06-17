package com.doctoravailability.gateway;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class GatewaySecurityFilter extends OncePerRequestFilter {

	private static final String ACCESS_COOKIE_NAME = "DHUB_ACCESS";
	private static final List<String> PUBLIC_PREFIXES = List.of("/actuator");
	private static final List<String> PUBLIC_EXACT_PATHS = List.of("/internal/status", "/auth/login", "/auth/register",
			"/auth/refresh", "/auth/logout", "/auth/csrf");
	private static final List<String> PUBLIC_GET_PREFIXES = List.of("/doctor/", "/hospital/");

	private final GatewayJwtService gatewayJwtService;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@Value("${app.gateway.security.enabled:true}")
	private boolean securityEnabled;

	public GatewaySecurityFilter(GatewayJwtService gatewayJwtService) {
		this.gatewayJwtService = gatewayJwtService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		if (!securityEnabled || isPublic(request)) {
			filterChain.doFilter(request, response);
			return;
		}

		String token = extractToken(request);
		if (token == null || token.isBlank()) {
			writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "Authentication required");
			return;
		}

		try {
			GatewayJwtPrincipal principal = gatewayJwtService.parseAccessToken(token);
			if (!isRoleAllowed(request, principal.role())) {
				writeError(response, HttpServletResponse.SC_FORBIDDEN, "You are not allowed to access this resource");
				return;
			}
			request.setAttribute("gatewayAuthenticatedUsername", principal.username());
			request.setAttribute("gatewayAuthenticatedRole", principal.role());
			filterChain.doFilter(request, response);
		} catch (JwtException exception) {
			writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired access token");
		}
	}

	private boolean isPublic(HttpServletRequest request) {
		String path = request.getRequestURI();
		if (HttpMethod.OPTIONS.matches(request.getMethod())) {
			return true;
		}
		if (PUBLIC_EXACT_PATHS.contains(path)) {
			return true;
		}
		if (PUBLIC_PREFIXES.stream().anyMatch(path::startsWith)) {
			return true;
		}
		return HttpMethod.GET.matches(request.getMethod()) && PUBLIC_GET_PREFIXES.stream().anyMatch(path::startsWith);
	}

	private boolean isRoleAllowed(HttpServletRequest request, String role) {
		String path = request.getRequestURI();
		if (path.startsWith("/internal/monitoring/")) {
			return "ADMIN".equals(role);
		}
		if (path.startsWith("/admin/")) {
			return "ADMIN".equals(role);
		}
		if (path.startsWith("/doctoravailability/") || path.startsWith("/doctor-weekly-schedule/")) {
			return "DOCTOR".equals(role) || "ADMIN".equals(role);
		}
		if (path.startsWith("/patient/")) {
			return "PATIENT".equals(role) || "ADMIN".equals(role);
		}
		if (path.startsWith("/availability/")) {
			return "PATIENT".equals(role) || "DOCTOR".equals(role) || "ADMIN".equals(role);
		}
		if (path.startsWith("/appointments/")) {
			return "PATIENT".equals(role) || "DOCTOR".equals(role) || "ADMIN".equals(role);
		}
		if (path.startsWith("/doctor/") || path.startsWith("/hospital/")) {
			return !HttpMethod.GET.matches(request.getMethod()) ? ("DOCTOR".equals(role) || "ADMIN".equals(role)) : true;
		}
		if (path.startsWith("/subscription/") || path.startsWith("/notifications/") || path.startsWith("/notification/")) {
			return "PATIENT".equals(role) || "ADMIN".equals(role);
		}
		return true;
	}

	private String extractToken(HttpServletRequest request) {
		String authorizationHeader = request.getHeader("Authorization");
		if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
			return authorizationHeader.substring(7).trim();
		}
		Cookie[] cookies = request.getCookies();
		if (cookies == null) {
			return null;
		}
		return Arrays.stream(cookies).filter(cookie -> ACCESS_COOKIE_NAME.equals(cookie.getName())).findFirst()
				.map(Cookie::getValue).orElse(null);
	}

	private void writeError(HttpServletResponse response, int statusCode, String message) throws IOException {
		response.setStatus(statusCode);
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		objectMapper.writeValue(response.getWriter(), new GatewaySecurityError(message));
	}

	private record GatewaySecurityError(String message) {
	}
}
