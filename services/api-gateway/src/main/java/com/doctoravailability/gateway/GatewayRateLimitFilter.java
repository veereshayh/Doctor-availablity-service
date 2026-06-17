package com.doctoravailability.gateway;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class GatewayRateLimitFilter extends OncePerRequestFilter {

	private static final Logger log = LoggerFactory.getLogger(GatewayRateLimitFilter.class);
	private static final long WINDOW_SECONDS = Duration.ofMinutes(1).toSeconds();

	private final ConcurrentHashMap<String, ExpiringCounter> counters = new ConcurrentHashMap<>();
	private final ObjectMapper objectMapper;

	@Value("${app.gateway.rate-limit.enabled:true}")
	private boolean rateLimitEnabled;

	@Value("${app.gateway.rate-limit.login.per-minute:30}")
	private int loginPerMinute;

	@Value("${app.gateway.rate-limit.register.per-minute:10}")
	private int registerPerMinute;

	@Value("${app.gateway.rate-limit.refresh.per-minute:60}")
	private int refreshPerMinute;

	public GatewayRateLimitFilter(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		RateLimitDecision decision = tryConsume(request);
		if (!decision.allowed()) {
			writeRateLimitResponse(request, response, decision);
			return;
		}
		filterChain.doFilter(request, response);
	}

	private RateLimitDecision tryConsume(HttpServletRequest request) {
		if (!rateLimitEnabled || isSafeMethod(request.getMethod())) {
			return RateLimitDecision.permitted();
		}

		String path = request.getRequestURI();
		int limit = resolveLimit(path);
		if (limit <= 0) {
			return RateLimitDecision.permitted();
		}

		String clientIp = resolveClientIp(request);
		String key = "gateway:rl:" + path + ":" + Objects.toString(clientIp, "unknown");
		WindowCounterState state = incrementCounter(key);
		if (state.count() > limit) {
			long retryAfterSeconds = Math.max(1, state.ttlSeconds());
			log.warn("Gateway rate limited path={} ip={} limit={}/minute retryAfterSeconds={}", path, clientIp, limit,
					retryAfterSeconds);
			return new RateLimitDecision(false, retryAfterSeconds, limit + "/minute");
		}
		return RateLimitDecision.permitted();
	}

	private boolean isSafeMethod(String method) {
		return HttpMethod.GET.matches(method) || HttpMethod.HEAD.matches(method) || HttpMethod.OPTIONS.matches(method);
	}

	private int resolveLimit(String path) {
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

	private WindowCounterState incrementCounter(String key) {
		long now = Instant.now().getEpochSecond();
		ExpiringCounter counter = counters.computeIfAbsent(key, ignored -> new ExpiringCounter(0, now + WINDOW_SECONDS));
		synchronized (counter) {
			if (counter.expiresAtEpochSeconds <= now) {
				counter.count = 0;
				counter.expiresAtEpochSeconds = now + WINDOW_SECONDS;
			}
			counter.count++;
			return new WindowCounterState(counter.count, Math.max(1, counter.expiresAtEpochSeconds - now));
		}
	}

	private String resolveClientIp(HttpServletRequest request) {
		String forwardedFor = request.getHeader("X-Forwarded-For");
		if (forwardedFor != null && !forwardedFor.isBlank()) {
			return forwardedFor.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}

	private void writeRateLimitResponse(HttpServletRequest request, HttpServletResponse response,
			RateLimitDecision decision) throws IOException {
		response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setHeader("Retry-After", String.valueOf(decision.retryAfterSeconds()));
		response.setHeader("X-RateLimit-Limit", decision.limitDescription());
		objectMapper.writeValue(response.getWriter(), new GatewayRateLimitError(
				OffsetDateTime.now().toString(),
				HttpStatus.TOO_MANY_REQUESTS.value(),
				HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase(),
				"Too many requests. Please try again later.",
				request.getRequestURI(),
				Map.of("limit", decision.limitDescription())));
	}

	private record RateLimitDecision(boolean allowed, long retryAfterSeconds, String limitDescription) {
		private static RateLimitDecision permitted() {
			return new RateLimitDecision(true, 0, "n/a");
		}
	}

	private record WindowCounterState(long count, long ttlSeconds) {
	}

	private static final class ExpiringCounter {
		private long count;
		private long expiresAtEpochSeconds;

		private ExpiringCounter(long count, long expiresAtEpochSeconds) {
			this.count = count;
			this.expiresAtEpochSeconds = expiresAtEpochSeconds;
		}
	}

	private record GatewayRateLimitError(
			String timestamp,
			int status,
			String error,
			String message,
			String path,
			Map<String, String> errors) {
	}
}
