package com.doctoravailability.integration;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import com.doctoravailability.model.AuthUser;
import com.doctoravailability.model.Doctor;
import com.doctoravailability.model.DoctorAvailability;
import com.doctoravailability.model.NotificationLog;
import com.doctoravailability.model.Patient;
import com.doctoravailability.model.PatientSubscription;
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
class OwnershipAuthorizationIntegrationTest {

	@Autowired
	private WebApplicationContext webApplicationContext;

	private MockMvc mockMvc;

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

	private Doctor doctorOne;
	private Doctor doctorTwo;
	private DoctorAvailability doctorOneAvailability;
	private Patient patientOne;
	private Patient patientTwo;
	private PatientSubscription patientOneSubscription;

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

		doctorOneAvailability = doctorAvailabilityRepository.save(buildAvailability(doctorOne));

		patientOne = patientRepository.save(
				buildPatient("Patient One", "9999999991", "patient1@mail.com", "Bengaluru", "SMS"));
		patientTwo = patientRepository.save(
				buildPatient("Patient Two", "9999999992", "patient2@mail.com", "Mysuru", "EMAIL"));

		patientOneSubscription = patientSubscriptionRepository.save(buildSubscription(patientOne, doctorOne));
		notificationLogRepository.save(buildNotification(patientOne, doctorOne));

		authUserRepository.save(buildAuthUser("doctor_one_user", UserRole.DOCTOR, doctorOne.getId(), null));
		authUserRepository.save(buildAuthUser("doctor_two_user", UserRole.DOCTOR, doctorTwo.getId(), null));
		authUserRepository.save(buildAuthUser("patient_one_user", UserRole.PATIENT, null, patientOne.getId()));
		authUserRepository.save(buildAuthUser("patient_two_user", UserRole.PATIENT, null, patientTwo.getId()));
	}

	@Test
	@WithMockUser(username = "doctor_two_user", roles = "DOCTOR")
	void doctorCannotGetAnotherDoctorProfile() throws Exception {
		mockMvc.perform(get("/doctor/{id}", doctorOne.getId())).andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "doctor_two_user", roles = "DOCTOR")
	void doctorCannotUpdateAnotherDoctorProfile() throws Exception {
		String body = """
				{
				  "doctorName": "Changed Doctor",
				  "specilazation": "Cardiology",
				  "hospitalName": "City Hospital",
				  "city": "Bengaluru"
				}
				""";

		mockMvc.perform(put("/doctor/{id}", doctorOne.getId()).with(csrf()).contentType(APPLICATION_JSON).content(body))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "doctor_two_user", roles = "DOCTOR")
	void doctorCannotDeleteAnotherDoctorProfile() throws Exception {
		mockMvc.perform(delete("/doctor/{id}", doctorOne.getId())).andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "doctor_two_user", roles = "DOCTOR")
	void doctorCannotCreateAvailabilityForAnotherDoctor() throws Exception {
		String body = """
				{
				  "doctorId": %d,
				  "doctorName": "Doctor One",
				  "specilazation": "Cardiology",
				  "hospitalName": "City Hospital",
				  "availableDate": "2099-01-01",
				  "startTime": "10:00:00",
				  "endTime": "12:00:00",
				  "availabilityStatus": "available",
				  "updatedBy": "admin"
				}
				""".formatted(doctorOne.getId());

		mockMvc.perform(post("/doctoravailability/").contentType(APPLICATION_JSON).content(body))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "doctor_two_user", roles = "DOCTOR")
	void doctorCannotGetAnotherDoctorAvailabilityById() throws Exception {
		mockMvc.perform(get("/doctoravailability/{id}", doctorOneAvailability.getId()))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "doctor_two_user", roles = "DOCTOR")
	void doctorCannotGetAnotherDoctorAvailabilityByDoctorId() throws Exception {
		mockMvc.perform(get("/doctoravailability/doctor/{doctorId}", doctorOne.getId()))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "doctor_two_user", roles = "DOCTOR")
	void doctorCannotUpdateAnotherDoctorAvailability() throws Exception {
		String body = """
				{
				  "doctorId": %d,
				  "doctorName": "Doctor One",
				  "specilazation": "Cardiology",
				  "hospitalName": "City Hospital",
				  "availableDate": "2099-01-02",
				  "startTime": "13:00:00",
				  "endTime": "16:00:00",
				  "availabilityStatus": "available",
				  "updatedBy": "admin"
				}
				""".formatted(doctorOne.getId());

		mockMvc.perform(
				put("/doctoravailability/{id}", doctorOneAvailability.getId()).contentType(APPLICATION_JSON).content(body))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "doctor_two_user", roles = "DOCTOR")
	void doctorCannotDeleteAnotherDoctorAvailability() throws Exception {
		mockMvc.perform(delete("/doctoravailability/{id}", doctorOneAvailability.getId()).with(csrf()))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "patient_two_user", roles = "PATIENT")
	void patientCannotGetAnotherPatientProfile() throws Exception {
		mockMvc.perform(get("/patient/{id}", patientOne.getId())).andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "patient_two_user", roles = "PATIENT")
	void patientCannotUpdateAnotherPatientProfile() throws Exception {
		String body = """
				{
				  "patientName": "Updated Patient",
				  "mobileNumber": "8888888888",
				  "email": "updated@mail.com",
				  "city": "Bengaluru",
				  "preferredNotificationType": "SMS",
				  "notificationEnabled": true
				}
				""";

		mockMvc.perform(put("/patient/{id}", patientOne.getId()).contentType(APPLICATION_JSON).content(body))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "patient_two_user", roles = "PATIENT")
	void patientCannotDeleteAnotherPatientProfile() throws Exception {
		mockMvc.perform(delete("/patient/{id}", patientOne.getId())).andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "patient_two_user", roles = "PATIENT")
	void patientCannotCreateSubscriptionForAnotherPatient() throws Exception {
		String body = """
				{
				  "patientId": %d,
				  "doctorId": %d,
				  "hospitalName": "City Hospital",
				  "specilazation": "Cardiology",
				  "city": "Bengaluru",
				  "requiredDate": "2099-01-03",
				  "active": true
				}
				""".formatted(patientOne.getId(), doctorOne.getId());

		mockMvc.perform(post("/subscription/").contentType(APPLICATION_JSON).content(body))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "patient_two_user", roles = "PATIENT")
	void patientCannotGetAnotherPatientSubscriptionById() throws Exception {
		mockMvc.perform(get("/subscription/{id}", patientOneSubscription.getId())).andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "patient_two_user", roles = "PATIENT")
	void patientCannotGetAnotherPatientSubscriptionsByPatientId() throws Exception {
		mockMvc.perform(get("/subscription/patient/{patientId}", patientOne.getId())).andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "patient_two_user", roles = "PATIENT")
	void patientCannotUpdateAnotherPatientSubscription() throws Exception {
		String body = """
				{
				  "patientId": %d,
				  "doctorId": %d,
				  "hospitalName": "City Hospital",
				  "specilazation": "Cardiology",
				  "city": "Bengaluru",
				  "requiredDate": "2099-01-04",
				  "active": true
				}
				""".formatted(patientOne.getId(), doctorOne.getId());

		mockMvc.perform(put("/subscription/{id}", patientOneSubscription.getId()).with(csrf()).contentType(APPLICATION_JSON)
				.content(body)).andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "patient_two_user", roles = "PATIENT")
	void patientCannotDeleteAnotherPatientSubscription() throws Exception {
		mockMvc.perform(delete("/subscription/{id}", patientOneSubscription.getId()).with(csrf()))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "patient_two_user", roles = "PATIENT")
	void patientCannotSendNotificationForAnotherPatient() throws Exception {
		String body = """
				{
				  "patientId": %d,
				  "doctorId": %d,
				  "hospitalName": "City Hospital",
				  "specilazation": "Cardiology",
				  "city": "Bengaluru",
				  "availableDate": "2099-01-05"
				}
				""".formatted(patientOne.getId(), doctorOne.getId());

		mockMvc.perform(post("/notification/send").with(csrf()).contentType(APPLICATION_JSON).content(body))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "patient_two_user", roles = "PATIENT")
	void patientCannotViewAnotherPatientNotifications() throws Exception {
		mockMvc.perform(get("/notification/patient/{patientId}", patientOne.getId())).andExpect(status().isForbidden());
	}

	private Doctor buildDoctor(String name, String specialization, String hospitalName, String city) {
		Doctor doctor = new Doctor();
		doctor.setDoctorName(name);
		doctor.setSpecilazation(specialization);
		doctor.setHospitalName(hospitalName);
		doctor.setCity(city);
		return doctor;
	}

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

	private PatientSubscription buildSubscription(Patient patient, Doctor doctor) {
		PatientSubscription subscription = new PatientSubscription();
		subscription.setPatientId(patient.getId());
		subscription.setDoctorId(doctor.getId());
		subscription.setHospitalName(doctor.getHospitalName());
		subscription.setSpecilazation(doctor.getSpecilazation());
		subscription.setCity(doctor.getCity());
		subscription.setRequiredDate(LocalDate.now().plusDays(3));
		subscription.setActive(true);
		return subscription;
	}

	private NotificationLog buildNotification(Patient patient, Doctor doctor) {
		NotificationLog log = new NotificationLog();
		log.setPatientId(patient.getId());
		log.setPatientName(patient.getPatientName());
		log.setNotificationType("SMS");
		log.setNotificationStatus("SENT");
		log.setRecipientAddress(patient.getMobileNumber());
		log.setMessage("Sample notification");
		log.setDoctorId(doctor.getId());
		log.setHospitalName(doctor.getHospitalName());
		log.setSpecilazation(doctor.getSpecilazation());
		log.setCity(doctor.getCity());
		log.setAvailableDate(LocalDate.now().plusDays(3));
		log.setSentAt(LocalDateTime.now());
		return log;
	}

	private AuthUser buildAuthUser(String username, UserRole role, Long doctorId, Long patientId) {
		AuthUser authUser = new AuthUser();
		authUser.setUsername(username);
		authUser.setPassword("encoded-password");
		authUser.setRole(role);
		authUser.setDoctorId(doctorId);
		authUser.setPatientId(patientId);
		authUser.setEnabled(true);
		return authUser;
	}
}
