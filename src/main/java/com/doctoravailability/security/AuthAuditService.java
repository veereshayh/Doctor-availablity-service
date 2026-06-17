package com.doctoravailability.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import io.micrometer.core.instrument.MeterRegistry;

@Service
public class AuthAuditService {

	private static final Logger log = LoggerFactory.getLogger(AuthAuditService.class);

	private final MeterRegistry meterRegistry;

	public AuthAuditService(MeterRegistry meterRegistry) {
		this.meterRegistry = meterRegistry;
	}

	public void logRateLimited(String endpoint, String ip, String limit, long retryAfterSeconds) {
		log.warn("auth audit: rate limited endpoint={} ip={} limit={} retryAfterSeconds={}", endpoint, ip, limit,
				retryAfterSeconds);
		increment("rate_limited", endpoint);
	}

	public void logLoginFailed(String username, String ip) {
		log.warn("auth audit: login failed username={} ip={}", username, ip);
		increment("login_failed", "/auth/login");
	}

	public void logLoginLocked(String username, String ip, long retryAfterSeconds) {
		log.warn("auth audit: login locked username={} ip={} retryAfterSeconds={}", username, ip, retryAfterSeconds);
		increment("login_locked", "/auth/login");
	}

	public void logLoginSucceeded(String username, String ip) {
		log.info("auth audit: login succeeded username={} ip={}", username, ip);
		increment("login_succeeded", "/auth/login");
	}

	private void increment(String event, String endpoint) {
		meterRegistry.counter("auth_security_events_total", "event", event, "endpoint", endpoint).increment();
	}
}

