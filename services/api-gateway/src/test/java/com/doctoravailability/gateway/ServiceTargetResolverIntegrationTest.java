package com.doctoravailability.gateway;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.net.URI;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(classes = ServiceTargetResolver.class, properties = {
		"spring.cloud.config.enabled=false",
		"eureka.client.enabled=false"
})
class ServiceTargetResolverIntegrationTest {

	@Autowired
	private ServiceTargetResolver serviceTargetResolver;

	@MockitoBean
	private LoadBalancerClient loadBalancerClient;

	@Test
	void resolvesLoadBalancedServiceUrlThroughSpringLoadBalancer() {
		when(loadBalancerClient.choose("doctor-service")).thenReturn(
				new DefaultServiceInstance("doctor-service-1", "doctor-service", "doctor-a", 8082, false));

		URI resolvedUri = serviceTargetResolver.resolve("lb://doctor-service", "/doctor/?page=0&size=10");

		assertThat(resolvedUri).isEqualTo(URI.create("http://doctor-a:8082/doctor/?page=0&size=10"));
	}

	@Test
	void preservesDirectServiceUrlWhenLoadBalancerSchemeIsNotUsed() {
		URI resolvedUri = serviceTargetResolver.resolve("http://patient-service:8083", "/patient/7");

		assertThat(resolvedUri).isEqualTo(URI.create("http://patient-service:8083/patient/7"));
	}
}
