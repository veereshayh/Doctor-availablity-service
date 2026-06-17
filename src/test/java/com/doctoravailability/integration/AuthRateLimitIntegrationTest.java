package com.doctoravailability.integration;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(properties = {
		"app.security.rate-limit.login.per-minute=3",
		"app.security.lockout.enabled=false"
})
@ActiveProfiles("test")
class AuthRateLimitIntegrationTest {

	@Autowired
	private WebApplicationContext webApplicationContext;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).apply(springSecurity()).build();
	}

	@Test
	void shouldReturn429WhenLoginRateLimitIsExceeded() throws Exception {
		String body = """
				{
				  "username": "doesnotmatter",
				  "password": "doesnotmatter"
				}
				""";

		// First 3 POSTs pass the rate limiter (they will still return 401/404 based on auth).
		for (int i = 0; i < 3; i++) {
			mockMvc.perform(post("/auth/login").with(csrf()).contentType(APPLICATION_JSON).content(body))
					.andExpect(status().is4xxClientError());
		}

		// 4th should be blocked by rate limiter.
		mockMvc.perform(post("/auth/login").with(csrf()).contentType(APPLICATION_JSON).content(body))
				.andExpect(status().isTooManyRequests());
	}
}

