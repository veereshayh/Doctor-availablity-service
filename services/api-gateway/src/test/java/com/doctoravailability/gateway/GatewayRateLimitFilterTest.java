package com.doctoravailability.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

class GatewayRateLimitFilterTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	void blocksLoginRequestsAfterConfiguredPerMinuteLimit() throws Exception {
		GatewayRateLimitFilter filter = newFilter(2, 10, 10);

		assertThat(doFilter(filter, "POST", "/auth/login", "10.0.0.7").getStatus()).isEqualTo(HttpStatus.OK.value());
		assertThat(doFilter(filter, "POST", "/auth/login", "10.0.0.7").getStatus()).isEqualTo(HttpStatus.OK.value());

		MockHttpServletResponse blockedResponse = doFilter(filter, "POST", "/auth/login", "10.0.0.7");

		assertThat(blockedResponse.getStatus()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS.value());
		assertThat(blockedResponse.getHeader("Retry-After")).isNotBlank();
		assertThat(blockedResponse.getHeader("X-RateLimit-Limit")).isEqualTo("2/minute");
		JsonNode body = objectMapper.readTree(blockedResponse.getContentAsString());
		assertThat(body.get("message").asText()).isEqualTo("Too many requests. Please try again later.");
		assertThat(body.get("path").asText()).isEqualTo("/auth/login");
	}

	@Test
	void doesNotLimitSafeGetRequests() throws Exception {
		GatewayRateLimitFilter filter = newFilter(1, 1, 1);

		MockHttpServletResponse firstResponse = doFilter(filter, "GET", "/auth/login", "10.0.0.8");
		MockHttpServletResponse secondResponse = doFilter(filter, "GET", "/auth/login", "10.0.0.8");

		assertThat(firstResponse.getStatus()).isEqualTo(HttpStatus.OK.value());
		assertThat(secondResponse.getStatus()).isEqualTo(HttpStatus.OK.value());
	}

	@Test
	void tracksDifferentClientIpsSeparately() throws Exception {
		GatewayRateLimitFilter filter = newFilter(1, 10, 10);

		assertThat(doFilter(filter, "POST", "/auth/login", "10.0.0.9").getStatus()).isEqualTo(HttpStatus.OK.value());
		assertThat(doFilter(filter, "POST", "/auth/login", "10.0.0.10").getStatus()).isEqualTo(HttpStatus.OK.value());
		assertThat(doFilter(filter, "POST", "/auth/login", "10.0.0.9").getStatus())
				.isEqualTo(HttpStatus.TOO_MANY_REQUESTS.value());
	}

	private GatewayRateLimitFilter newFilter(int loginLimit, int registerLimit, int refreshLimit) {
		GatewayRateLimitFilter filter = new GatewayRateLimitFilter(objectMapper);
		ReflectionTestUtils.setField(filter, "rateLimitEnabled", true);
		ReflectionTestUtils.setField(filter, "loginPerMinute", loginLimit);
		ReflectionTestUtils.setField(filter, "registerPerMinute", registerLimit);
		ReflectionTestUtils.setField(filter, "refreshPerMinute", refreshLimit);
		return filter;
	}

	private MockHttpServletResponse doFilter(GatewayRateLimitFilter filter, String method, String path, String clientIp)
			throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest(method, path);
		request.setRemoteAddr("127.0.0.1");
		request.addHeader("X-Forwarded-For", clientIp);
		MockHttpServletResponse response = new MockHttpServletResponse();
		filter.doFilter(request, response, new MockFilterChain());
		return response;
	}
}
