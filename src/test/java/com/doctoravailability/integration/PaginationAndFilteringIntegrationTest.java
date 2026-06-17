package com.doctoravailability.integration;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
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
import com.doctoravailability.model.Hospital;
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
class PaginationAndFilteringIntegrationTest {

	@Autowired
	private WebApplicationContext webApplicationContext;

	@Autowired
	private HospitalRepository hospitalRepository;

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
	private AuthUserRepository authUserRepository;

	private MockMvc mockMvc;

	private Doctor doctorOne;
	private Doctor doctorTwo;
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

		Hospital h1 = new Hospital();
		h1.setHospitalName("Apollo");
		h1.setAddress("Road 1");
		h1.setCity("Bengaluru");
		hospitalRepository.save(h1);

		Hospital h2 = new Hospital();
		h2.setHospitalName("CityCare");
		h2.setAddress("Road 2");
		h2.setCity("Bengaluru");
		hospitalRepository.save(h2);

		Hospital h3 = new Hospital();
		h3.setHospitalName("Metro");
		h3.setAddress("Road 3");
		h3.setCity("Mysuru");
		hospitalRepository.save(h3);

		doctorOne = new Doctor();
		doctorOne.setDoctorName("Doctor One");
		doctorOne.setSpecilazation("Cardiology");
		doctorOne.setHospitalName("Apollo");
		doctorOne.setCity("Bengaluru");
		doctorOne = doctorRepository.save(doctorOne);

		doctorTwo = new Doctor();
		doctorTwo.setDoctorName("Doctor Two");
		doctorTwo.setSpecilazation("Neurology");
		doctorTwo.setHospitalName("Metro");
		doctorTwo.setCity("Mysuru");
		doctorTwo = doctorRepository.save(doctorTwo);

		DoctorAvailability a1 = new DoctorAvailability();
		a1.setDoctorId(doctorOne.getId());
		a1.setDoctorName(doctorOne.getDoctorName());
		a1.setSpecilazation(doctorOne.getSpecilazation());
		a1.setHospitalName(doctorOne.getHospitalName());
		a1.setAvailableDate(LocalDate.now().plusDays(2));
		a1.setStartTime(LocalTime.of(10, 0));
		a1.setEndTime(LocalTime.of(12, 0));
		a1.setAvailabilityStatus("available");
		a1.setUpdatedBy("admin");
		a1.setLastUpdatedTime(LocalDateTime.now());
		doctorAvailabilityRepository.save(a1);

		DoctorAvailability a2 = new DoctorAvailability();
		a2.setDoctorId(doctorOne.getId());
		a2.setDoctorName(doctorOne.getDoctorName());
		a2.setSpecilazation(doctorOne.getSpecilazation());
		a2.setHospitalName(doctorOne.getHospitalName());
		a2.setAvailableDate(LocalDate.now().plusDays(3));
		a2.setStartTime(LocalTime.of(14, 0));
		a2.setEndTime(LocalTime.of(16, 0));
		a2.setAvailabilityStatus("unavailable");
		a2.setUpdatedBy("admin");
		a2.setLastUpdatedTime(LocalDateTime.now());
		doctorAvailabilityRepository.save(a2);

		patientOne = new Patient();
		patientOne.setPatientName("Patient One");
		patientOne.setMobileNumber("9999999991");
		patientOne.setEmail("p1@mail.com");
		patientOne.setCity("Bengaluru");
		patientOne.setPreferredNotificationType("SMS");
		patientOne.setNotificationEnabled(true);
		patientOne = patientRepository.save(patientOne);

		Patient patientTwo = new Patient();
		patientTwo.setPatientName("Patient Two");
		patientTwo.setMobileNumber("9999999992");
		patientTwo.setEmail("p2@mail.com");
		patientTwo.setCity("Mysuru");
		patientTwo.setPreferredNotificationType("EMAIL");
		patientTwo.setNotificationEnabled(true);
		patientTwo = patientRepository.save(patientTwo);

		PatientSubscription s1 = new PatientSubscription();
		s1.setPatientId(patientOne.getId());
		s1.setDoctorId(doctorOne.getId());
		s1.setHospitalName("Apollo");
		s1.setSpecilazation("Cardiology");
		s1.setCity("Bengaluru");
		s1.setRequiredDate(LocalDate.now().plusDays(2));
		s1.setActive(true);
		patientSubscriptionRepository.save(s1);

		PatientSubscription s2 = new PatientSubscription();
		s2.setPatientId(patientOne.getId());
		s2.setDoctorId(doctorOne.getId());
		s2.setHospitalName("Apollo");
		s2.setSpecilazation("Cardiology");
		s2.setCity("Bengaluru");
		s2.setRequiredDate(LocalDate.now().plusDays(4));
		s2.setActive(false);
		patientSubscriptionRepository.save(s2);

		NotificationLog n1 = new NotificationLog();
		n1.setPatientId(patientOne.getId());
		n1.setPatientName(patientOne.getPatientName());
		n1.setNotificationType("SMS");
		n1.setNotificationStatus("SENT");
		n1.setRecipientAddress(patientOne.getMobileNumber());
		n1.setMessage("M1");
		n1.setDoctorId(doctorOne.getId());
		n1.setHospitalName("Apollo");
		n1.setSpecilazation("Cardiology");
		n1.setCity("Bengaluru");
		n1.setAvailableDate(LocalDate.now().plusDays(2));
		n1.setSentAt(LocalDateTime.now().minusDays(1));
		notificationLogRepository.save(n1);

		NotificationLog n2 = new NotificationLog();
		n2.setPatientId(patientOne.getId());
		n2.setPatientName(patientOne.getPatientName());
		n2.setNotificationType("EMAIL");
		n2.setNotificationStatus("SKIPPED");
		n2.setRecipientAddress(patientOne.getEmail());
		n2.setMessage("M2");
		n2.setDoctorId(doctorOne.getId());
		n2.setHospitalName("Apollo");
		n2.setSpecilazation("Cardiology");
		n2.setCity("Bengaluru");
		n2.setAvailableDate(LocalDate.now().plusDays(2));
		n2.setSentAt(LocalDateTime.now());
		notificationLogRepository.save(n2);

		authUserRepository.save(buildAuthUser("doctor_owner", UserRole.DOCTOR, doctorOne.getId(), null));
		authUserRepository.save(buildAuthUser("patient_owner", UserRole.PATIENT, null, patientOne.getId()));
		authUserRepository.save(buildAuthUser("doctor_other", UserRole.DOCTOR, doctorTwo.getId(), null));
		authUserRepository.save(buildAuthUser("patient_other", UserRole.PATIENT, null, patientTwo.getId()));
	}

	@Test
	@WithMockUser(username = "doctor_owner", roles = "DOCTOR")
	void shouldPaginateAndFilterHospitals() throws Exception {
		mockMvc.perform(get("/hospital/").param("city", "Bengaluru").param("page", "0").param("size", "1")
				.param("sortBy", "id").param("sortDir", "asc")).andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1)).andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(1)).andExpect(jsonPath("$.totalElements").value(2))
				.andExpect(jsonPath("$.totalPages").value(2));
	}

	@Test
	@WithMockUser(username = "doctor_owner", roles = "DOCTOR")
	void shouldFilterHospitalsByHospitalNameAndReturnCamelCaseFields() throws Exception {
		mockMvc.perform(get("/hospital/").param("hospitalName", "apollo").param("page", "0").param("size", "10"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].hospitalName").value("Apollo"))
				.andExpect(jsonPath("$.content[0].address").value("Road 1"))
				.andExpect(jsonPath("$.content[0].city").value("Bengaluru"));
	}

	@Test
	@WithMockUser(username = "doctor_owner", roles = "DOCTOR")
	void shouldFilterDoctorAndAvailabilityWithOwnership() throws Exception {
		mockMvc.perform(get("/doctor/").param("specilazation", "Cardio").param("page", "0").param("size", "5"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].id").value(doctorOne.getId()));

		mockMvc.perform(get("/doctoravailability/").param("availabilityStatus", "available").param("page", "0")
				.param("size", "10")).andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].availabilityStatus").value("available"));
	}

	@Test
	@WithMockUser(username = "patient_owner", roles = "PATIENT")
	void shouldFilterPatientSubscriptionAndNotificationWithOwnership() throws Exception {
		mockMvc.perform(get("/patient/").param("city", "Bengaluru").param("page", "0").param("size", "10"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].id").value(patientOne.getId()));

		mockMvc.perform(get("/subscription/").param("active", "true").param("page", "0").param("size", "10"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].active").value(true));

		mockMvc.perform(get("/notification/").param("notificationType", "SMS").param("page", "0").param("size", "10"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].notificationType").value("SMS"));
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
