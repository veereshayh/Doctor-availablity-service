package com.doctoravailability.integration;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.doctoravailability.model.Doctor;
import com.doctoravailability.model.DoctorVerificationStatus;
import com.doctoravailability.model.Patient;
import com.doctoravailability.repo.AuthUserRepository;
import com.doctoravailability.repo.DoctorAvailabilityRepository;
import com.doctoravailability.repo.DoctorRepository;
import com.doctoravailability.repo.HospitalRepository;
import com.doctoravailability.repo.NotificationLogRepository;
import com.doctoravailability.repo.PatientRepository;
import com.doctoravailability.repo.PatientSubscriptionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.context.WebApplicationContext;

import jakarta.servlet.http.Cookie;

@SpringBootTest
@ActiveProfiles("test")
class JwtOwnershipFlowIntegrationTest {

	@Autowired
	private WebApplicationContext webApplicationContext;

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

	private Doctor doctorOne;
	private Doctor doctorTwo;
	private Patient patientOne;
	private Patient patientTwo;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).apply(springSecurity()).build();

		notificationLogRepository.deleteAllInBatch();
		patientSubscriptionRepository.deleteAllInBatch();
		doctorAvailabilityRepository.deleteAllInBatch();
		authUserRepository.deleteAllInBatch();
		doctorRepository.deleteAllInBatch();
		patientRepository.deleteAllInBatch();
		hospitalRepository.deleteAllInBatch();

		doctorOne = doctorRepository.save(buildDoctor("Doctor One", "Cardiology", "City Hospital", "Bengaluru"));
		doctorTwo = doctorRepository.save(buildDoctor("Doctor Two", "Cardiology", "City Hospital", "Bengaluru"));
		patientOne = patientRepository.save(
				buildPatient("Patient One", "9999999991", "patient1@mail.com", "Bengaluru", "SMS"));
		patientTwo = patientRepository.save(
				buildPatient("Patient Two", "9999999992", "patient2@mail.com", "Mysuru", "EMAIL"));
	}

	@Test
	void doctorJwtCanAccessOwnDataAndIsBlockedFromOthers() throws Exception {
		registerDoctorUser("doctor_jwt_user", "pass123", doctorOne.getId());
		String token = loginAndGetToken("doctor_jwt_user", "pass123");

		mockMvc.perform(get("/doctor/{id}", doctorOne.getId()).header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());

		mockMvc.perform(get("/doctor/{id}", doctorTwo.getId()).header("Authorization", "Bearer " + token))
				.andExpect(status().isForbidden());
	}

	@Test
	void patientJwtCanAccessOwnDataAndCannotCreateForAnotherPatient() throws Exception {
		registerPatientUser("patient_jwt_user", "pass123", patientOne.getId());
		String token = loginAndGetToken("patient_jwt_user", "pass123");

		mockMvc.perform(get("/patient/{id}", patientOne.getId()).header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());

		mockMvc.perform(get("/patient/{id}", patientTwo.getId()).header("Authorization", "Bearer " + token))
				.andExpect(status().isForbidden());

		String ownSubscription = """
				{
				  "patientId": %d,
				  "doctorId": %d,
				  "hospitalName": "City Hospital",
				  "specilazation": "Cardiology",
				  "city": "Bengaluru",
				  "requiredDate": "2099-01-20",
				  "active": true
				}
				""".formatted(patientOne.getId(), doctorOne.getId());

		String anotherPatientSubscription = """
				{
				  "patientId": %d,
				  "doctorId": %d,
				  "hospitalName": "City Hospital",
				  "specilazation": "Cardiology",
				  "city": "Bengaluru",
				  "requiredDate": "2099-01-21",
				  "active": true
				}
				""".formatted(patientTwo.getId(), doctorOne.getId());

		mockMvc.perform(post("/subscription/").header("Authorization", "Bearer " + token).contentType(APPLICATION_JSON)
				.with(csrf()).content(ownSubscription)).andExpect(status().isOk());

		mockMvc.perform(post("/subscription/").header("Authorization", "Bearer " + token).contentType(APPLICATION_JSON)
				.with(csrf()).content(anotherPatientSubscription)).andExpect(status().isForbidden());
	}

	@Test
	void patientCanSearchDoctorByName() throws Exception {
		registerPatientUser("patient_search_user", "pass123", patientOne.getId());
		String token = loginAndGetToken("patient_search_user", "pass123");

		mockMvc.perform(get("/patient/doctors/search-by-name").param("doctorName", "Doctor")
				.header("Authorization", "Bearer " + token)).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2)).andExpect(jsonPath("$[0].doctorName").exists());
	}

	@Test
	void cookieAuthWorksWithoutAuthorizationHeader() throws Exception {
		registerDoctorUser("doctor_cookie_user", "pass123", doctorOne.getId());
		MvcResult loginResult = mockMvc.perform(post("/auth/login").with(csrf()).contentType(APPLICATION_JSON)
				.content("""
						{
						  "username": "doctor_cookie_user",
						  "password": "pass123"
						}
						""")).andExpect(status().isOk()).andReturn();

		String setCookie = loginResult.getResponse().getHeader("Set-Cookie");
		String cookieValue = extractCookieValue(setCookie, "AUTH_TOKEN");

		mockMvc.perform(get("/doctor/{id}", doctorOne.getId()).cookie(new Cookie("AUTH_TOKEN", cookieValue)))
				.andExpect(status().isOk());
	}

	private void registerDoctorUser(String username, String password, Long doctorId) throws Exception {
		MockMultipartFile certificate = new MockMultipartFile("doctorCertificate", "certificate.pdf",
				"application/pdf", "%PDF-1.4 test".getBytes());

		mockMvc.perform(multipart("/auth/register").file(certificate).with(csrf())
				.param("username", username)
				.param("password", password)
				.param("role", "DOCTOR")
				.param("doctorId", String.valueOf(doctorId)))
				.andExpect(status().isOk());
		authUserRepository.findByUsername(username).ifPresent(authUser -> {
			authUser.setDoctorVerified(true);
			authUser.setDoctorVerificationStatus(DoctorVerificationStatus.APPROVED);
			authUserRepository.save(authUser);
		});
	}

	private void registerPatientUser(String username, String password, Long patientId) throws Exception {
		mockMvc.perform(multipart("/auth/register").with(csrf())
				.param("username", username)
				.param("password", password)
				.param("role", "PATIENT")
				.param("patientId", String.valueOf(patientId)))
				.andExpect(status().isOk());
	}

	private String loginAndGetToken(String username, String password) throws Exception {
		String request = """
				{
				  "username": "%s",
				  "password": "%s"
				}
				""".formatted(username, password);

		MvcResult result = mockMvc.perform(post("/auth/login").with(csrf()).contentType(APPLICATION_JSON).content(request))
				.andExpect(status().isOk())
				.andReturn();

		return extractToken(result.getResponse().getContentAsString());
	}

	private String extractToken(String jsonResponse) {
		String tokenPrefix = "\"token\":\"";
		int startIndex = jsonResponse.indexOf(tokenPrefix);
		if (startIndex < 0) {
			throw new IllegalStateException("Token not found in auth response: " + jsonResponse);
		}
		startIndex += tokenPrefix.length();
		int endIndex = jsonResponse.indexOf("\"", startIndex);
		if (endIndex < 0) {
			throw new IllegalStateException("Token end quote not found in auth response: " + jsonResponse);
		}
		return jsonResponse.substring(startIndex, endIndex);
	}

	private String extractCookieValue(String setCookieHeader, String cookieName) {
		if (setCookieHeader == null || setCookieHeader.isBlank()) {
			throw new IllegalStateException("Set-Cookie header is missing");
		}
		String prefix = cookieName + "=";
		int startIndex = setCookieHeader.indexOf(prefix);
		if (startIndex < 0) {
			throw new IllegalStateException("Cookie not found in Set-Cookie header: " + setCookieHeader);
		}
		startIndex += prefix.length();
		int endIndex = setCookieHeader.indexOf(";", startIndex);
		if (endIndex < 0) {
			return setCookieHeader.substring(startIndex);
		}
		return setCookieHeader.substring(startIndex, endIndex);
	}

	private Doctor buildDoctor(String name, String specialization, String hospitalName, String city) {
		Doctor doctor = new Doctor();
		doctor.setDoctorName(name);
		doctor.setSpecilazation(specialization);
		doctor.setHospitalName(hospitalName);
		doctor.setCity(city);
		return doctor;
	}

	private Patient buildPatient(String name, String mobile, String email, String city, String notificationType) {
		Patient patient = new Patient();
		patient.setPatientName(name);
		patient.setMobileNumber(mobile);
		patient.setEmail(email);
		patient.setCity(city);
		patient.setPreferredNotificationType(notificationType);
		patient.setNotificationEnabled(true);
		return patient;
	}
}
