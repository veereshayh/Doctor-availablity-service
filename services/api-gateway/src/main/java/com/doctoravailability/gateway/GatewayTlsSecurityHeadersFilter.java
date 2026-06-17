package com.doctoravailability.gateway;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class GatewayTlsSecurityHeadersFilter extends OncePerRequestFilter {

	@Value("${app.gateway.tls.require-https:false}")
	private boolean requireHttps;

	@Value("${app.gateway.tls.hsts-enabled:true}")
	private boolean hstsEnabled;

	@Value("${app.gateway.tls.hsts-max-age-seconds:31536000}")
	private long hstsMaxAgeSeconds;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		if (requireHttps && !isHttps(request)) {
			response.setStatus(HttpServletResponse.SC_UPGRADE_REQUIRED);
			response.setContentType("application/json");
			response.getWriter().write("{\"message\":\"HTTPS is required\"}");
			return;
		}

		response.setHeader("X-Content-Type-Options", "nosniff");
		response.setHeader("X-Frame-Options", "DENY");
		response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
		if (hstsEnabled && isHttps(request)) {
			response.setHeader("Strict-Transport-Security",
					"max-age=" + hstsMaxAgeSeconds + "; includeSubDomains");
		}
		filterChain.doFilter(request, response);
	}

	private boolean isHttps(HttpServletRequest request) {
		String forwardedProto = request.getHeader("X-Forwarded-Proto");
		return request.isSecure() || "https".equalsIgnoreCase(forwardedProto);
	}
}
