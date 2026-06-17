package com.doctoravailability.gateway;

import java.net.URI;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class ServiceTargetResolver {

	private final LoadBalancerClient loadBalancerClient;

	public ServiceTargetResolver(LoadBalancerClient loadBalancerClient) {
		this.loadBalancerClient = loadBalancerClient;
	}

	public URI resolve(String baseUrl, HttpServletRequest request) {
		String query = request.getQueryString();
		String pathAndQuery = request.getRequestURI() + (query == null ? "" : "?" + query);
		return resolve(baseUrl, pathAndQuery);
	}

	public URI resolve(String baseUrl, String pathAndQuery) {
		if (baseUrl != null && baseUrl.startsWith("lb://")) {
			String serviceId = baseUrl.substring("lb://".length());
			ServiceInstance instance = loadBalancerClient.choose(serviceId);
			if (instance == null) {
				throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
						"No healthy service instances found for: " + serviceId);
			}
			return URI.create(instance.getUri().toString() + pathAndQuery);
		}
		return URI.create(baseUrl + pathAndQuery);
	}
}
