package com.doctoravailability.security;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.doctoravailability.exception.ApiErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {

	@Autowired
	private AuthSecurityService authSecurityService;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private AuthAuditService authAuditService;

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String path = request.getRequestURI();
		if (path == null) {
			return true;
		}
		// Only protect auth endpoints the user asked for.
		return !("/auth/login".equals(path) || "/auth/register".equals(path) || "/auth/refresh".equals(path));
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String ip = AuthSecurityService.resolveClientIp(request);
		String path = request.getRequestURI();
		String method = request.getMethod();

		AuthSecurityService.RateLimitDecision decision = authSecurityService.tryConsumeRateLimit(path, method, ip);
		if (!decision.allowed()) {
			authAuditService.logRateLimited(path, ip, decision.limitDescription(), decision.retryAfterSeconds());
			writeRateLimitResponse(response, request, decision);
			return;
		}

		filterChain.doFilter(request, response);
	}

	private void writeRateLimitResponse(HttpServletResponse response, HttpServletRequest request,
			AuthSecurityService.RateLimitDecision decision) throws IOException {
		response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		if (decision.retryAfterSeconds() > 0) {
			response.setHeader("Retry-After", String.valueOf(decision.retryAfterSeconds()));
		}
		ApiErrorResponse body = new ApiErrorResponse(OffsetDateTime.now().toString(), HttpStatus.TOO_MANY_REQUESTS.value(),
				HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase(), "Too many requests. Please try again later.",
				request.getRequestURI(), Map.of("limit", decision.limitDescription()));
		response.getWriter().write(objectMapper.writeValueAsString(body));
	}
}
