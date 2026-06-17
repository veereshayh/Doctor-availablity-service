package com.doctoravailability.gateway;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/internal")
public class GatewayStatusController {

	private static final String HEALTH_PATH = "/actuator/health";
	private static final String PROCESS_UPTIME_PATH = "/actuator/metrics/process.uptime";
	private static final String PROMETHEUS_HEALTH_PATH = "/-/healthy";
	private static final String GRAFANA_HEALTH_PATH = "/api/health";
	private static final String LOKI_HEALTH_PATH = "/ready";
	private static final String PROMTAIL_HEALTH_PATH = "/ready";

	@Value("${services.auth.url:http://localhost:8081}")
	private String authServiceUrl;

	@Value("${services.doctor.url:http://localhost:8082}")
	private String doctorServiceUrl;

	@Value("${services.patient.url:http://localhost:8083}")
	private String patientServiceUrl;

	@Value("${services.availability.url:http://localhost:8084}")
	private String availabilityServiceUrl;

	@Value("${services.notification.url:http://localhost:8085}")
	private String notificationServiceUrl;

	@Value("${services.admin.url:http://localhost:8086}")
	private String adminServiceUrl;

	@Value("${services.eureka.url:http://eureka-service:8761}")
	private String eurekaServiceUrl;

	@Value("${services.config.url:http://config-service:8888}")
	private String configServiceUrl;

	@Value("${services.prometheus.url:http://prometheus:9090}")
	private String prometheusUrl;

	@Value("${services.grafana.url:http://grafana:3000}")
	private String grafanaUrl;

	@Value("${services.loki.url:http://loki:3100}")
	private String lokiUrl;

	@Value("${services.promtail.url:http://promtail:9080}")
	private String promtailUrl;

	private final HttpClient httpClient = HttpClient.newHttpClient();
	private final ServiceTargetResolver serviceTargetResolver;
	private final ObjectMapper objectMapper = new ObjectMapper();

	public GatewayStatusController(ServiceTargetResolver serviceTargetResolver) {
		this.serviceTargetResolver = serviceTargetResolver;
	}

	@GetMapping("/status")
	public Map<String, Object> status() {
		return Map.of(
			"service", "api-gateway",
			"status", "running",
			"owns", "routing, CORS, JWT checks and public backend entry point",
			"routes", routes()
		);
	}

	@GetMapping(value = "/monitoring/services", produces = MediaType.APPLICATION_JSON_VALUE)
	public Map<String, Object> serviceHealths() {
		return Map.of(
			"generatedBy", "api-gateway",
			"services", List.of(
				gatewayHealth(),
				remoteServiceHealth("auth", "Auth Service", authServiceUrl),
				remoteServiceHealth("doctor", "Doctor Service", doctorServiceUrl),
				remoteServiceHealth("patient", "Patient Service", patientServiceUrl),
				remoteServiceHealth("availability", "Availability Service", availabilityServiceUrl),
				remoteServiceHealth("notification", "Notification Service", notificationServiceUrl),
				remoteServiceHealth("admin", "Admin Service", adminServiceUrl),
				remoteServiceHealth("eureka", "Eureka Service", eurekaServiceUrl),
				remoteServiceHealth("config", "Config Service", configServiceUrl),
				remoteServiceHealth("prometheus", "Prometheus", prometheusUrl, PROMETHEUS_HEALTH_PATH),
				remoteServiceHealth("grafana", "Grafana", grafanaUrl, GRAFANA_HEALTH_PATH),
				remoteServiceHealth("loki", "Loki", lokiUrl, LOKI_HEALTH_PATH),
				remoteServiceHealth("promtail", "Promtail", promtailUrl, PROMTAIL_HEALTH_PATH)
			)
		);
	}

	private List<Map<String, String>> routes() {
		return List.of(
			route("/auth/**", authServiceUrl),
			route("/doctor/**", doctorServiceUrl),
			route("/hospital/**", doctorServiceUrl),
			route("/patient/**", patientServiceUrl),
			route("/patient/search/**", patientServiceUrl),
			route("/doctoravailability/**", availabilityServiceUrl),
			route("/doctor-weekly-schedule/**", availabilityServiceUrl),
			route("/subscription/**", notificationServiceUrl),
			route("/notifications/**", notificationServiceUrl),
			route("/notification/**", notificationServiceUrl),
			route("/admin/**", adminServiceUrl)
		);
	}

	private Map<String, String> route(String path, String target) {
		return Map.of("path", path, "target", target);
	}

	private Map<String, Object> gatewayHealth() {
		Map<String, Object> service = new LinkedHashMap<>();
		service.put("key", "gateway");
		service.put("name", "API Gateway");
		service.put("status", "UP");
		service.put("target", "local");
		service.put("summary", "Public entry point, JWT checks, routing, and request correlation.");
		service.put("reachable", true);
		service.put("responseTimeMs", 0L);
		service.put("checkedAt", Instant.now().toString());
		return service;
	}

	private Map<String, Object> remoteServiceHealth(String key, String name, String baseUrl) {
		return remoteServiceHealth(key, name, baseUrl, HEALTH_PATH);
	}

	private Map<String, Object> remoteServiceHealth(String key, String name, String baseUrl, String healthPath) {
		Map<String, Object> service = new LinkedHashMap<>();
		service.put("key", key);
		service.put("name", name);
		service.put("target", baseUrl);
		service.put("summary", defaultSummary(key));
		long startedAt = System.nanoTime();
		try {
			URI targetUri = serviceTargetResolver.resolve(baseUrl, healthPath);
			HttpRequest request = HttpRequest.newBuilder(targetUri)
					.header(RequestCorrelationFilter.REQUEST_ID_HEADER, "monitoring-" + key)
					.GET()
					.build();
			HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
			service.put("status", extractStatus(response.body(), response.statusCode()));
			service.put("reachable", response.statusCode() >= 200 && response.statusCode() < 300);
			service.put("httpStatus", response.statusCode());
			service.put("checkedAt", Instant.now().toString());
			service.put("responseTimeMs", calculateDurationMs(startedAt));
			if (HEALTH_PATH.equals(healthPath) && response.statusCode() >= 200 && response.statusCode() < 300) {
				Double uptimeSeconds = fetchUptimeSeconds(baseUrl, key);
				if (uptimeSeconds != null) {
					service.put("uptimeSeconds", uptimeSeconds);
				}
			}
		} catch (IOException | InterruptedException | RuntimeException exception) {
			if (exception instanceof InterruptedException) {
				Thread.currentThread().interrupt();
			}
			service.put("status", "DOWN");
			service.put("reachable", false);
			service.put("checkedAt", Instant.now().toString());
			service.put("responseTimeMs", calculateDurationMs(startedAt));
			service.put("error", exception.getMessage());
		}
		return service;
	}

	private String extractStatus(String responseBody, int statusCode) {
		if (responseBody != null && !responseBody.isBlank()) {
			try {
				JsonNode root = objectMapper.readTree(responseBody);
				JsonNode statusNode = root.get("status");
				if (statusNode != null && !statusNode.isNull()) {
					return statusNode.asText();
				}
			} catch (Exception ignored) {
			}
		}
		return statusCode >= 200 && statusCode < 300 ? "UP" : "DOWN";
	}

	private Double fetchUptimeSeconds(String baseUrl, String key) {
		try {
			URI targetUri = serviceTargetResolver.resolve(baseUrl, PROCESS_UPTIME_PATH);
			HttpRequest request = HttpRequest.newBuilder(targetUri)
					.header(RequestCorrelationFilter.REQUEST_ID_HEADER, "monitoring-uptime-" + key)
					.GET()
					.build();
			HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() < 200 || response.statusCode() >= 300) {
				return null;
			}
			JsonNode root = objectMapper.readTree(response.body());
			JsonNode measurements = root.get("measurements");
			if (measurements == null || !measurements.isArray()) {
				return null;
			}
			for (JsonNode measurement : measurements) {
				if ("VALUE".equalsIgnoreCase(measurement.path("statistic").asText())) {
					return measurement.path("value").asDouble();
				}
			}
		} catch (Exception ignored) {
		}
		return null;
	}

	private long calculateDurationMs(long startedAt) {
		return Math.max(0L, (System.nanoTime() - startedAt) / 1_000_000L);
	}

	private String defaultSummary(String key) {
		return switch (key) {
			case "auth" -> "Login, registration, sessions, cookies, and JWT issuing.";
			case "doctor" -> "Doctor profiles, certificates, photos, and hospital directory.";
			case "patient" -> "Patient profiles and patient-facing search orchestration.";
			case "availability" -> "Doctor schedules, weekly timings, and availability lookup.";
			case "notification" -> "Care subscriptions, unread updates, and care messages.";
			case "admin" -> "Admin approvals, verification decisions, and operational oversight.";
			case "eureka" -> "Service registry and discovery visibility for the microservices cluster.";
			case "config" -> "Centralized configuration source for the microservices stack.";
			case "prometheus" -> "Metrics scraping, storage, and alert-ready time-series collection.";
			case "grafana" -> "Operational dashboards and visual observability workspace.";
			case "loki" -> "Centralized log storage for service and container logs.";
			case "promtail" -> "Log shipping agent that forwards Docker container logs into Loki.";
			default -> "Microservice health status.";
		};
	}
}
