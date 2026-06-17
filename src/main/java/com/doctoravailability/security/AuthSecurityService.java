package com.doctoravailability.security;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.security.store.AuthProtectionStore;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Brute-force protection backed by an {@link AuthProtectionStore}.
 */
@Service
public class AuthSecurityService {

	public record RateLimitDecision(boolean allowed, long retryAfterSeconds, String limitDescription) {
	}

	private static final long WINDOW_MS = Duration.ofMinutes(1).toMillis();

	@Value("${app.security.rate-limit.enabled:true}")
	private boolean rateLimitEnabled;

	@Value("${app.security.rate-limit.login.per-minute:30}")
	private int loginPerMinute;

	@Value("${app.security.rate-limit.register.per-minute:10}")
	private int registerPerMinute;

	@Value("${app.security.rate-limit.refresh.per-minute:60}")
	private int refreshPerMinute;

	@Value("${app.security.lockout.enabled:true}")
	private boolean lockoutEnabled;

	@Value("${app.security.lockout.max-failures:5}")
	private int lockoutMaxFailures;

	@Value("${app.security.lockout.window-seconds:900}")
	private long lockoutWindowSeconds;

	@Value("${app.security.lockout.lock-seconds:900}")
	private long lockoutSeconds;

	private final AuthProtectionStore authProtectionStore;

	public AuthSecurityService(AuthProtectionStore authProtectionStore) {
		this.authProtectionStore = authProtectionStore;
	}

	public RateLimitDecision tryConsumeRateLimit(String path, String method, String ip) {
		if (!rateLimitEnabled) {
			return new RateLimitDecision(true, 0, "disabled");
		}

		// Only rate limit state-changing requests. GET /auth/csrf etc should not be limited here.
		if (method == null || method.equalsIgnoreCase("GET") || method.equalsIgnoreCase("HEAD")
				|| method.equalsIgnoreCase("OPTIONS")) {
			return new RateLimitDecision(true, 0, "n/a");
		}

		int limit = resolvePerMinuteLimit(path);
		if (limit <= 0) {
			return new RateLimitDecision(true, 0, "n/a");
		}

		String key = "rl:" + path + ":" + Objects.toString(ip, "unknown");
		AuthProtectionStore.WindowCounterState state = authProtectionStore.incrementRateLimitCounter(key,
				WINDOW_MS / 1000);
		if (state.count() > limit) {
			return new RateLimitDecision(false, Math.max(1, state.ttlSeconds()), limit + "/minute");
		}
		return new RateLimitDecision(true, 0, limit + "/minute");
	}

	public void assertLoginNotLocked(String username, String ip) {
		if (!lockoutEnabled) {
			return;
		}
		if (username == null || username.isBlank()) {
			return;
		}
		String key = lockKey(username, ip);
		Instant now = Instant.now();
		Long lockedUntilEpochSeconds = authProtectionStore.getLockedUntilEpochSeconds(key);
		if (lockedUntilEpochSeconds == null) {
			return;
		}
		Instant lockedUntil = Instant.ofEpochSecond(lockedUntilEpochSeconds);
		if (lockedUntil.isAfter(now)) {
			long secondsLeft = Math.max(1, Duration.between(now, lockedUntil).getSeconds());
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
					"Too many failed login attempts. Try again after " + secondsLeft + " seconds.");
		}
		authProtectionStore.clearFailureState(failureKey(username, ip), key);
	}

	public long getRemainingLockSeconds(String username, String ip) {
		if (!lockoutEnabled || username == null || username.isBlank()) {
			return 0;
		}
		Long lockedUntilEpochSeconds = authProtectionStore.getLockedUntilEpochSeconds(lockKey(username, ip));
		if (lockedUntilEpochSeconds == null) {
			return 0;
		}
		long remaining = lockedUntilEpochSeconds - Instant.now().getEpochSecond();
		return Math.max(0, remaining);
	}

	/**
	 * Record a login failure and return true if the account is now locked.
	 */
	public boolean recordLoginFailure(String username, String ip) {
		if (!lockoutEnabled) {
			return false;
		}
		if (username == null || username.isBlank()) {
			return false;
		}
		String failureKey = failureKey(username, ip);
		String lockKey = lockKey(username, ip);
		Instant now = Instant.now();
		Long existingLock = authProtectionStore.getLockedUntilEpochSeconds(lockKey);
		if (existingLock != null && existingLock > now.getEpochSecond()) {
			return true;
		}
		long failures = authProtectionStore.incrementFailureCount(failureKey, lockoutWindowSeconds);
		if (failures >= lockoutMaxFailures) {
			authProtectionStore.setLockedUntil(lockKey, now.plusSeconds(lockoutSeconds), lockoutSeconds);
			return true;
		}
		return false;
	}

	public void recordLoginSuccess(String username, String ip) {
		if (!lockoutEnabled) {
			return;
		}
		if (username == null || username.isBlank()) {
			return;
		}
		authProtectionStore.clearFailureState(failureKey(username, ip), lockKey(username, ip));
	}

	private int resolvePerMinuteLimit(String path) {
		if ("/auth/login".equals(path)) {
			return loginPerMinute;
		}
		if ("/auth/register".equals(path)) {
			return registerPerMinute;
		}
		if ("/auth/refresh".equals(path)) {
			return refreshPerMinute;
		}
		return 0;
	}

	private String failureKey(String username, String ip) {
		return "lf:" + username.trim().toLowerCase() + ":" + Objects.toString(ip, "unknown");
	}

	private String lockKey(String username, String ip) {
		return "ll:" + username.trim().toLowerCase() + ":" + Objects.toString(ip, "unknown");
	}

	static String resolveClientIp(HttpServletRequest request) {
		if (request == null) {
			return null;
		}
		String forwardedFor = request.getHeader("X-Forwarded-For");
		if (forwardedFor != null && !forwardedFor.isBlank()) {
			return forwardedFor.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}

}
