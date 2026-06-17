package com.doctoravailability.integration;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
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
import org.springframework.mock.web.MockMultipartFile;

import com.doctoravailability.model.Doctor;
import com.doctoravailability.repo.DoctorRepository;

@SpringBootTest(properties = {
		"app.security.rate-limit.enabled=false",
		"app.security.lockout.enabled=true",
		"app.security.lockout.max-failures=3",
		"app.security.lockout.lock-seconds=900",
		"app.security.lockout.window-seconds=900"
})
@ActiveProfiles("test")
class AuthLockoutIntegrationTest {

	@Autowired
	private WebApplicationContext webApplicationContext;

	@Autowired
	private DoctorRepository doctorRepository;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).apply(springSecurity()).build();
	}

	@Test
	void shouldLockAfterRepeatedFailedLogins() throws Exception {
		Doctor d = new Doctor();
		d.setDoctorName("Lockout Doctor");
		d.setSpecilazation("Cardiology");
		d.setHospitalName("Apollo");
		d.setCity("Bengaluru");
		d = doctorRepository.save(d);

		MockMultipartFile certificate = new MockMultipartFile("doctorCertificate", "certificate.pdf",
				"application/pdf", "%PDF-1.4 test".getBytes());
		mockMvc.perform(multipart("/auth/register").file(certificate).with(csrf())
				.param("username", "lock_user")
				.param("password", "correctPass123")
				.param("role", "DOCTOR")
				.param("doctorId", String.valueOf(d.getId()))).andExpect(status().isOk());

		String badLogin = """
				{
				  "username": "lock_user",
				  "password": "wrong"
				}
				""";

		mockMvc.perform(post("/auth/login").with(csrf()).contentType(APPLICATION_JSON).content(badLogin))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/auth/login").with(csrf()).contentType(APPLICATION_JSON).content(badLogin))
				.andExpect(status().isUnauthorized());

		// 3rd failure triggers lockout.
		mockMvc.perform(post("/auth/login").with(csrf()).contentType(APPLICATION_JSON).content(badLogin))
				.andExpect(status().isTooManyRequests());

		// Subsequent attempt also blocked.
		mockMvc.perform(post("/auth/login").with(csrf()).contentType(APPLICATION_JSON).content(badLogin))
				.andExpect(status().isTooManyRequests());
	}
}
