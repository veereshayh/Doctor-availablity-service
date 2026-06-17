package com.doctoravailability.gateway;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;

@Service
public class GatewayProxyService {

	private static final List<String> SKIPPED_REQUEST_HEADERS = List.of(
			"host",
			"content-length",
			"connection",
			"keep-alive",
			"proxy-authenticate",
			"proxy-authorization",
			"te",
			"trailer",
			"transfer-encoding",
			"upgrade",
			"expect",
			"x-request-id");
	private static final List<String> SKIPPED_RESPONSE_HEADERS = List.of("transfer-encoding", "connection");

	private final ServiceTargetResolver serviceTargetResolver;
	private final CircuitBreaker circuitBreaker;
	private final Retry readRetry;
	private final HttpClient httpClient;
	private final Duration requestTimeout;

	public GatewayProxyService(ServiceTargetResolver serviceTargetResolver,
			CircuitBreakerFactory<?, ?> circuitBreakerFactory,
			RetryRegistry retryRegistry,
			@Value("${app.gateway.proxy.connect-timeout:3s}") Duration connectTimeout,
			@Value("${app.gateway.proxy.request-timeout:8s}") Duration requestTimeout) {
		this.serviceTargetResolver = serviceTargetResolver;
		this.circuitBreaker = circuitBreakerFactory.create("gatewayProxy");
		this.readRetry = retryRegistry.retry("gatewayRead");
		this.httpClient = HttpClient.newBuilder().connectTimeout(connectTimeout).build();
		this.requestTimeout = requestTimeout;
	}

	public ResponseEntity<byte[]> forward(String serviceName, String serviceUrl, HttpServletRequest request, byte[] body) {
		Supplier<ResponseEntity<byte[]>> requestSupplier = () -> send(serviceUrl, request, body);
		Supplier<ResponseEntity<byte[]>> protectedSupplier = isRetryableRead(request)
				? Retry.decorateSupplier(readRetry, requestSupplier)
				: requestSupplier;
		return circuitBreaker.run(protectedSupplier, throwable -> fallback(serviceName, throwable));
	}

	/**
	 * Allows automatic retries only for methods defined as safe by HTTP. Write
	 * operations remain single-attempt to prevent duplicate business changes.
	 */
	private boolean isRetryableRead(HttpServletRequest request) {
		return "GET".equalsIgnoreCase(request.getMethod()) || "HEAD".equalsIgnoreCase(request.getMethod())
				|| "OPTIONS".equalsIgnoreCase(request.getMethod());
	}

	private ResponseEntity<byte[]> send(String serviceUrl, HttpServletRequest request, byte[] body) {
		try {
			URI targetUri = serviceTargetResolver.resolve(serviceUrl, request);
			HttpRequest.Builder builder = HttpRequest.newBuilder(targetUri).timeout(requestTimeout);
			request.getHeaderNames().asIterator().forEachRemaining(name -> {
				if (!SKIPPED_REQUEST_HEADERS.contains(name.toLowerCase())) {
					builder.header(name, request.getHeader(name));
				}
			});
			builder.header(RequestCorrelationFilter.REQUEST_ID_HEADER, resolveRequestId(request));
			addAuthenticatedPrincipalHeaders(request, builder);

			byte[] payload = body != null ? body : new byte[0];
			builder.method(request.getMethod(), payload.length == 0
					? HttpRequest.BodyPublishers.noBody()
					: HttpRequest.BodyPublishers.ofByteArray(payload));

			HttpResponse<byte[]> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofByteArray());
			HttpHeaders headers = new HttpHeaders();
			response.headers().map().forEach((name, values) -> {
				if (!SKIPPED_RESPONSE_HEADERS.contains(name.toLowerCase())) {
					headers.addAll(name, values);
				}
			});
			return new ResponseEntity<>(response.body(), headers, HttpStatusCode.valueOf(response.statusCode()));
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Gateway proxy request was interrupted",
					exception);
		} catch (IOException exception) {
			throw new ResponseStatusException(resolveStatus(exception), "Gateway proxy request failed", exception);
		} catch (IllegalArgumentException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Gateway proxy target is invalid", exception);
		}
	}

	private ResponseEntity<byte[]> fallback(String serviceName, Throwable throwable) {
		HttpStatus status = resolveFallbackStatus(throwable);
		String message = "{\"message\":\"" + serviceName + " is temporarily unavailable. Please try again shortly.\"}";
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		return new ResponseEntity<>(message.getBytes(java.nio.charset.StandardCharsets.UTF_8), headers, status);
	}

	private HttpStatus resolveFallbackStatus(Throwable throwable) {
		Throwable root = unwrap(throwable);
		if (root instanceof ResponseStatusException responseStatusException
				&& responseStatusException.getStatusCode() instanceof HttpStatus httpStatus) {
			return httpStatus;
		}
		if (root instanceof TimeoutException) {
			return HttpStatus.GATEWAY_TIMEOUT;
		}
		return HttpStatus.SERVICE_UNAVAILABLE;
	}

	private HttpStatus resolveStatus(IOException exception) {
		if (exception instanceof java.net.http.HttpTimeoutException || exception.getCause() instanceof TimeoutException) {
			return HttpStatus.GATEWAY_TIMEOUT;
		}
		if (exception instanceof ConnectException) {
			return HttpStatus.SERVICE_UNAVAILABLE;
		}
		return HttpStatus.BAD_GATEWAY;
	}

	private Throwable unwrap(Throwable throwable) {
		Throwable current = throwable;
		while (current.getCause() != null && current.getCause() != current) {
			current = current.getCause();
		}
		return current;
	}

	private String resolveRequestId(HttpServletRequest request) {
		Object requestId = request.getAttribute(RequestCorrelationFilter.REQUEST_ID_ATTRIBUTE);
		if (requestId instanceof String requestIdValue && !requestIdValue.isBlank()) {
			return requestIdValue;
		}
		String headerValue = request.getHeader(RequestCorrelationFilter.REQUEST_ID_HEADER);
		return headerValue != null ? headerValue : "";
	}

	private void addAuthenticatedPrincipalHeaders(HttpServletRequest request, HttpRequest.Builder builder) {
		Object username = request.getAttribute("gatewayAuthenticatedUsername");
		Object role = request.getAttribute("gatewayAuthenticatedRole");
		if (username instanceof String usernameValue && !usernameValue.isBlank()) {
			builder.header("X-Authenticated-User", usernameValue);
		}
		if (role instanceof String roleValue && !roleValue.isBlank()) {
			builder.header("X-Authenticated-Role", roleValue);
		}
	}
}
