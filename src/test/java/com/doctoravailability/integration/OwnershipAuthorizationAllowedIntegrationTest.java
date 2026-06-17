package com.doctoravailability.integration;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.doctoravailability.model.AuthUser;
import com.doctoravailability.model.Doctor;
import com.doctoravailability.model.DoctorAvailability;
import com.doctoravailability.model.DoctorVerificationStatus;
import com.doctoravailability.model.Patient;
import com.doctoravailability.model.UserRole;
import com.doctoravailability.repo.AuthUserRepository;
import com.doctoravailability.repo.DoctorAvailabilityRepository;
import com.doctoravailability.repo.DoctorRepository;
import com.doctoravailability.repo.HospitalRepository;
import com.doctoravailability.repo.NotificationLogRepository;
import com.doctoravailability.repo.PatientRepository;
import com.doctoravailability.repo.PatientSubscriptionRepository;

@SpringBootTest
@ActiveProfiles("test")
class OwnershipAuthorizationAllowedIntegrationTest {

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
	private Patient patientOne;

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
		patientOne = patientRepository.save(
				buildPatient("Patient One", "9999999991", "patient1@mail.com", "Bengaluru", "SMS"));

		authUserRepository.save(buildAuthUser("doctor_one_user", UserRole.DOCTOR, doctorOne.getId(), null));
		authUserRepository.save(buildAuthUser("patient_one_user", UserRole.PATIENT, null, patientOne.getId()));
	}

	@Test
	@WithMockUser(username = "doctor_one_user", roles = "DOCTOR")
	void doctorCanReadUpdateAndCreateOwnAvailability() throws Exception {
		String updateDoctorBody = """
				{
				  "doctorName": "Doctor One Updated",
				  "specilazation": "Cardiology",
				  "hospitalName": "City Hospital",
				  "city": "Bengaluru"
				}
				""";
		String createAvailabilityBody = """
				{
				  "doctorId": %d,
				  "doctorName": "Doctor One Updated",
				  "specilazation": "Cardiology",
				  "hospitalName": "City Hospital",
				  "availableDate": "2099-01-10",
				  "startTime": "10:00:00",
				  "endTime": "12:00:00",
				  "availabilityStatus": "available",
				  "updatedBy": "doctor"
				}
				""".formatted(doctorOne.getId());

		mockMvc.perform(get("/doctor/{id}", doctorOne.getId())).andExpect(status().isOk());
		mockMvc.perform(put("/doctor/{id}", doctorOne.getId()).with(csrf()).contentType(APPLICATION_JSON)
				.content(updateDoctorBody))
				.andExpect(status().isOk());
		mockMvc.perform(post("/doctoravailability/").with(csrf()).contentType(APPLICATION_JSON)
				.content(createAvailabilityBody))
				.andExpect(status().isOk());
		mockMvc.perform(get("/doctoravailability/doctor/{doctorId}", doctorOne.getId())).andExpect(status().isOk());
	}

	@Test
	@WithMockUser(username = "patient_one_user", roles = "PATIENT")
	void patientCanReadUpdateSubscribeAndSendNotification() throws Exception {
		String updatePatientBody = """
				{
				  "patientName": "Patient One Updated",
				  "mobileNumber": "9999999991",
				  "email": "patient1-updated@mail.com",
				  "city": "Bengaluru",
				  "preferredNotificationType": "SMS",
				  "notificationEnabled": true
				}
				""";
		String createSubscriptionBody = """
				{
				  "patientId": %d,
				  "doctorId": %d,
				  "hospitalName": "City Hospital",
				  "specilazation": "Cardiology",
				  "city": "Bengaluru",
				  "requiredDate": "2099-01-11",
				  "active": true
				}
				""".formatted(patientOne.getId(), doctorOne.getId());
		String sendNotificationBody = """
				{
				  "patientId": %d,
				  "doctorId": %d,
				  "hospitalName": "City Hospital",
				  "specilazation": "Cardiology",
				  "city": "Bengaluru",
				  "availableDate": "2099-01-11"
				}
				""".formatted(patientOne.getId(), doctorOne.getId());

		mockMvc.perform(get("/patient/{id}", patientOne.getId())).andExpect(status().isOk());
		mockMvc.perform(put("/patient/{id}", patientOne.getId()).with(csrf()).contentType(APPLICATION_JSON)
				.content(updatePatientBody))
				.andExpect(status().isOk());
		mockMvc.perform(post("/subscription/").with(csrf()).contentType(APPLICATION_JSON).content(createSubscriptionBody))
				.andExpect(status().isOk());
		mockMvc.perform(post("/notification/send").with(csrf()).contentType(APPLICATION_JSON)
				.content(sendNotificationBody))
				.andExpect(status().isOk());
		mockMvc.perform(get("/notification/patient/{patientId}", patientOne.getId())).andExpect(status().isOk());
	}

	private Doctor buildDoctor(String name, String specialization, String hospitalName, String city) {
		Doctor doctor = new Doctor();
		doctor.setDoctorName(name);
		doctor.setSpecilazation(specialization);
		doctor.setHospitalName(hospitalName);
		doctor.setCity(city);
		return doctor;
	}

	@SuppressWarnings("unused")
	private DoctorAvailability buildAvailability(Doctor doctor) {
		DoctorAvailability availability = new DoctorAvailability();
		availability.setDoctorId(doctor.getId());
		availability.setDoctorName(doctor.getDoctorName());
		availability.setSpecilazation(doctor.getSpecilazation());
		availability.setHospitalName(doctor.getHospitalName());
		availability.setAvailableDate(LocalDate.now().plusDays(3));
		availability.setStartTime(LocalTime.of(10, 0));
		availability.setEndTime(LocalTime.of(12, 0));
		availability.setAvailabilityStatus("available");
		availability.setUpdatedBy("admin");
		availability.setLastUpdatedTime(LocalDateTime.now());
		return availability;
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

	private AuthUser buildAuthUser(String username, UserRole role, Long doctorId, Long patientId) {
		AuthUser authUser = new AuthUser();
		authUser.setUsername(username);
		authUser.setPassword("encoded-password");
		authUser.setRole(role);
		authUser.setDoctorId(doctorId);
		authUser.setPatientId(patientId);
		authUser.setEnabled(true);
		authUser.setDoctorVerified(role != UserRole.DOCTOR || doctorId != null);
		authUser.setDoctorVerificationStatus(
				role == UserRole.DOCTOR ? DoctorVerificationStatus.APPROVED : DoctorVerificationStatus.APPROVED);
		return authUser;
	}
}
