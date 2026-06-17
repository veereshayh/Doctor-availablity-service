package com.doctoravailability.integration;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.mock.web.MockMultipartFile;

import com.jayway.jsonpath.JsonPath;
import com.doctoravailability.model.Doctor;
import com.doctoravailability.repo.AuthUserRepository;
import com.doctoravailability.repo.DoctorAvailabilityRepository;
import com.doctoravailability.repo.DoctorRepository;
import com.doctoravailability.repo.HospitalRepository;
import com.doctoravailability.repo.NotificationLogRepository;
import com.doctoravailability.repo.PatientRepository;
import com.doctoravailability.repo.PatientSubscriptionRepository;
import com.doctoravailability.repo.RefreshTokenRepository;

import jakarta.servlet.http.Cookie;

@SpringBootTest
@ActiveProfiles("test")
class RefreshTokenFlowIntegrationTest {

	@Autowired
	private WebApplicationContext webApplicationContext;

	@Autowired
	private RefreshTokenRepository refreshTokenRepository;

	@Autowired
	private AuthUserRepository authUserRepository;

	@Autowired
	private DoctorRepository doctorRepository;

	@Autowired
	private DoctorAvailabilityRepository doctorAvailabilityRepository;

	@Autowired
	private PatientRepository patientRepository;

	@Autowired
	private PatientSubscriptionRepository patientSubscriptionRepository;

	@Autowired
	private NotificationLogRepository notificationLogRepository;

	@Autowired
	private HospitalRepository hospitalRepository;

	private MockMvc mockMvc;

	private Long doctorId;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).apply(springSecurity()).build();

		notificationLogRepository.deleteAllInBatch();
		patientSubscriptionRepository.deleteAllInBatch();
		doctorAvailabilityRepository.deleteAllInBatch();
		refreshTokenRepository.deleteAllInBatch();
		authUserRepository.deleteAllInBatch();
		doctorRepository.deleteAllInBatch();
		patientRepository.deleteAllInBatch();
		hospitalRepository.deleteAllInBatch();

		Doctor doctor = new Doctor();
		doctor.setDoctorName("Refresh Doctor");
		doctor.setSpecilazation("Cardiology");
		doctor.setHospitalName("Apollo");
		doctor.setCity("Bengaluru");
		doctor = doctorRepository.save(doctor);
		doctorId = doctor.getId();
	}

	@Test
	void shouldRotateRefreshTokenAndRevokeOnLogout() throws Exception {
		registerDoctorUser("refresh_user", "secret123");

		MvcResult loginResult = mockMvc.perform(post("/auth/login").with(csrf()).contentType(APPLICATION_JSON).content("""
				{
				  "username": "refresh_user",
				  "password": "secret123"
				}
				""")).andExpect(status().isOk()).andReturn();

		String oldRefreshToken = extractCookieValue(loginResult.getResponse().getHeaders("Set-Cookie"), "REFRESH_TOKEN");

		MvcResult refreshResult = mockMvc
				.perform(post("/auth/refresh").with(csrf()).cookie(new Cookie("REFRESH_TOKEN", oldRefreshToken)))
				.andExpect(status().isOk()).andReturn();

		String newRefreshToken = extractCookieValue(refreshResult.getResponse().getHeaders("Set-Cookie"), "REFRESH_TOKEN");

		mockMvc.perform(post("/auth/refresh").with(csrf()).cookie(new Cookie("REFRESH_TOKEN", oldRefreshToken)))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(post("/auth/refresh").with(csrf()).cookie(new Cookie("REFRESH_TOKEN", newRefreshToken)))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(post("/auth/logout").with(csrf()).cookie(new Cookie("REFRESH_TOKEN", newRefreshToken)))
				.andExpect(status().isOk());

		mockMvc.perform(post("/auth/refresh").with(csrf()).cookie(new Cookie("REFRESH_TOKEN", newRefreshToken)))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void shouldListAndRevokeSpecificSession() throws Exception {
		registerDoctorUser("session_user", "secret123");

		mockMvc.perform(post("/auth/login").with(csrf()).contentType(APPLICATION_JSON).content("""
				{
				  "username": "session_user",
				  "password": "secret123"
				}
				""")).andExpect(status().isOk());

		MvcResult secondLogin = mockMvc.perform(post("/auth/login").with(csrf()).contentType(APPLICATION_JSON).content("""
				{
				  "username": "session_user",
				  "password": "secret123"
				}
				""")).andExpect(status().isOk()).andReturn();

		String authToken = extractCookieValue(secondLogin.getResponse().getHeaders("Set-Cookie"), "AUTH_TOKEN");
		String currentRefreshToken = extractCookieValue(secondLogin.getResponse().getHeaders("Set-Cookie"),
				"REFRESH_TOKEN");

		MvcResult sessionsResult = mockMvc
				.perform(get("/auth/sessions").cookie(new Cookie("AUTH_TOKEN", authToken),
						new Cookie("REFRESH_TOKEN", currentRefreshToken)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(3)).andReturn();

		Number sessionToRevokeValue = JsonPath.read(sessionsResult.getResponse().getContentAsString(), "$[1].sessionId");
		Long sessionToRevoke = sessionToRevokeValue.longValue();

		mockMvc.perform(delete("/auth/sessions/{sessionId}", sessionToRevoke).with(csrf())
				.cookie(new Cookie("AUTH_TOKEN", authToken)))
				.andExpect(status().isOk());

		mockMvc.perform(get("/auth/sessions").cookie(new Cookie("AUTH_TOKEN", authToken),
				new Cookie("REFRESH_TOKEN", currentRefreshToken))).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2));
	}

	private String extractCookieValue(List<String> setCookieHeaders, String cookieName) {
		String prefix = cookieName + "=";
		for (String header : setCookieHeaders) {
			if (header.startsWith(prefix)) {
				int endIndex = header.indexOf(";");
				if (endIndex < 0) {
					return header.substring(prefix.length());
				}
				return header.substring(prefix.length(), endIndex);
			}
		}
		throw new IllegalStateException("Cookie not found: " + cookieName);
	}

	private void registerDoctorUser(String username, String password) throws Exception {
		MockMultipartFile certificate = new MockMultipartFile("doctorCertificate", "certificate.pdf",
				"application/pdf", "%PDF-1.4 test".getBytes());
		mockMvc.perform(multipart("/auth/register").file(certificate).with(csrf())
				.param("username", username)
				.param("password", password)
				.param("role", "DOCTOR")
				.param("doctorId", String.valueOf(doctorId))).andExpect(status().isOk());
	}
}
