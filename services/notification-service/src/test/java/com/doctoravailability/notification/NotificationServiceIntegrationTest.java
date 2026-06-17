package com.doctoravailability.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.doctoravailability.notification.repo.NotificationLogRepository;
import com.doctoravailability.notification.repo.PatientSubscriptionRepository;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
		"spring.config.import=",
		"eureka.client.enabled=false",
		"spring.datasource.url=jdbc:h2:mem:notification_service_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.flyway.enabled=false" })
class NotificationServiceIntegrationTest {

	private static final String AUTH_USER_HEADER = "X-Authenticated-User";
	private static final String AUTH_ROLE_HEADER = "X-Authenticated-Role";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private NotificationLogRepository notificationLogRepository;

	@Autowired
	private PatientSubscriptionRepository patientSubscriptionRepository;

	@BeforeEach
	void cleanDatabase() {
		notificationLogRepository.deleteAll();
		patientSubscriptionRepository.deleteAll();
	}

	@Test
	void publishesAvailabilityUpdateToMatchingSubscription() throws Exception {
		createSubscriptionAndPublishAvailability();

		assertThat(patientSubscriptionRepository.count()).isEqualTo(1);
		assertThat(notificationLogRepository.count()).isEqualTo(1);

		mockMvc.perform(get("/notifications/patient/11/unread-count")
						.header(AUTH_USER_HEADER, "patient1")
						.header(AUTH_ROLE_HEADER, "PATIENT"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.unreadCount").value(1));

		mockMvc.perform(get("/notifications/patient/11")
						.header(AUTH_USER_HEADER, "patient1")
						.header(AUTH_ROLE_HEADER, "PATIENT"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].deliveryChannels").value("APP"))
				.andExpect(jsonPath("$.content[0].deliveryStatus").value("SENT"));
	}

	@Test
	void canMarkNotificationAsRead() throws Exception {
		createSubscriptionAndPublishAvailability();
		Long notificationId = notificationLogRepository.findAll().get(0).getId();

		mockMvc.perform(patch("/notifications/{id}/read", notificationId)
						.header(AUTH_USER_HEADER, "patient1")
						.header(AUTH_ROLE_HEADER, "PATIENT"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.unread").value(false));
	}

	private void createSubscriptionAndPublishAvailability() throws Exception {
		mockMvc.perform(post("/subscription/")
				.header(AUTH_USER_HEADER, "patient1")
				.header(AUTH_ROLE_HEADER, "PATIENT")
				.contentType("application/json")
				.content("""
						{
						  "patientId": 11,
						  "doctorId": 7,
						  "doctorName": "Rajeev",
						  "hospitalName": "Apollo Central Hospital",
						  "specilazation": "dental",
						  "city": "Hyderabad",
						  "active": true
						}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.patientId").value(11));

		mockMvc.perform(post("/notifications/availability")
				.header(AUTH_USER_HEADER, "doctor1")
				.header(AUTH_ROLE_HEADER, "DOCTOR")
				.contentType("application/json")
				.content("""
						{
						  "doctorId": 7,
						  "doctorName": "Rajeev",
						  "hospitalName": "Apollo Central Hospital",
						  "specilazation": "dental",
						  "city": "Hyderabad",
						  "availableDate": "2026-06-01",
						  "startTime": "10:00:00",
						  "endTime": "17:00:00",
						  "availabilityStatus": "available",
						  "patientMessage": "Available as usual"
						}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.createdNotifications").value(1));
	}
}
