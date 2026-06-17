package com.doctoravailability.auth.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class SecurityPropertiesValidator {

	private static final String DEFAULT_DEV_SECRET = "change-this-dev-secret-at-least-32-characters-long";

	@Value("${app.jwt.secret}")
	private String jwtSecret;

	@Value("${app.security.allow-default-dev-secret:true}")
	private boolean allowDefaultDevSecret;

	@PostConstruct
	void validate() {
		if (jwtSecret == null || jwtSecret.length() < 32) {
			throw new IllegalStateException("app.jwt.secret must be at least 32 characters long");
		}
		if (!allowDefaultDevSecret && DEFAULT_DEV_SECRET.equals(jwtSecret)) {
			throw new IllegalStateException(
					"Default development JWT secret is not allowed when app.security.allow-default-dev-secret=false");
		}
	}
}
