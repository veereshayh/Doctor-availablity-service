package com.doctoravailability.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.dto.DoctorAvailabilityResponseDto;
import com.doctoravailability.dto.NotificationRequest;
import com.doctoravailability.dto.NotificationResponse;
import com.doctoravailability.dto.PatientSearchResponse;
import com.doctoravailability.model.Doctor;
import com.doctoravailability.model.DoctorAvailability;
import com.doctoravailability.model.NotificationLog;
import com.doctoravailability.model.Patient;
import com.doctoravailability.model.PatientSubscription;
import com.doctoravailability.repo.DoctorRepository;
import com.doctoravailability.repo.NotificationLogRepository;
import com.doctoravailability.repo.PatientRepository;
import com.doctoravailability.repo.PatientSubscriptionRepository;
import com.doctoravailability.security.OwnershipAuthorizationService;
import com.doctoravailability.service.PatientSearchService;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

	@Mock
	private PatientRepository patientRepository;

	@Mock
	private PatientSearchService patientSearchService;

	@Mock
	private NotificationLogRepository notificationLogRepository;

	@Mock
	private PatientSubscriptionRepository patientSubscriptionRepository;

	@Mock
	private DoctorRepository doctorRepository;

	@Mock
	private OwnershipAuthorizationService ownershipAuthorizationService;

	@InjectMocks
	private NotificationServiceImpl notificationService;

	@Test
	void shouldSendNotificationAndPersistLog() {
		LocalDate date = LocalDate.of(2026, 4, 10);
		Patient patient = buildPatient(1L, "Suresh", "9999999999", "suresh@gmail.com", "Hyderabad", "SMS", true);
		DoctorAvailabilityResponseDto availabilityResponse = new DoctorAvailabilityResponseDto(10L, 2L, "Dr Ravi",
				"Cardiology", "Apollo", null, "Hyderabad", null, date, LocalTime.of(10, 0), LocalTime.of(12, 0), "available",
				null, LocalDateTime.now(), "admin");
		PatientSearchResponse searchResponse = new PatientSearchResponse(true, "Requested doctor is available on " + date,
				availabilityResponse, List.of());
		NotificationRequest request = new NotificationRequest(1L, 2L, null, null, null, date);

		when(patientRepository.findPatientById(1L)).thenReturn(patient);
		when(patientSearchService.searchDoctorAvailability(2L, null, null, null, date)).thenReturn(searchResponse);
		when(notificationLogRepository.save(any(NotificationLog.class))).thenAnswer(invocation -> {
			NotificationLog notificationLog = invocation.getArgument(0);
			notificationLog.setId(100L);
			return notificationLog;
		});

		NotificationResponse response = notificationService.sendAvailabilityNotification(request);

		assertThat(response.getNotificationStatus()).isEqualTo("SENT");
		assertThat(response.getRecipientAddress()).isEqualTo("9999999999");
		assertThat(response.getNotificationId()).isEqualTo(100L);

		ArgumentCaptor<NotificationLog> notificationLogCaptor = ArgumentCaptor.forClass(NotificationLog.class);
		verify(notificationLogRepository).save(notificationLogCaptor.capture());
		assertThat(notificationLogCaptor.getValue().getMessage()).contains("Hello Suresh");
	}

	@Test
	void shouldTriggerAutomaticNotificationForMatchingSubscription() {
		LocalDate date = LocalDate.of(2026, 4, 10);
		DoctorAvailability availability = buildDoctorAvailability(10L, 2L, "Dr Ravi", "Cardiology", "Apollo", date,
				LocalTime.of(10, 0), LocalTime.of(12, 0), "available", "admin");
		PatientSubscription subscription = buildPatientSubscription(3L, 1L, 2L, "Apollo", "Cardiology", "Hyderabad",
				date, true);
		Patient patient = buildPatient(1L, "Suresh", "9999999999", "suresh@gmail.com", "Hyderabad", "SMS", true);
		Doctor doctor = buildDoctor(2L, "Dr Ravi", "Cardiology", "Apollo", "Hyderabad");
		PatientSearchResponse searchResponse = new PatientSearchResponse(true, "Requested doctor is available on " + date,
				new DoctorAvailabilityResponseDto(10L, 2L, "Dr Ravi", "Cardiology", "Apollo", null,
						"Hyderabad", null, date, LocalTime.of(10, 0), LocalTime.of(12, 0), "available", null, LocalDateTime.now(), "admin"),
				List.of());

		when(patientSubscriptionRepository.findActiveSubscriptionsForAvailabilityDate(date)).thenReturn(List.of(subscription));
		when(doctorRepository.findDoctorById(2L)).thenReturn(doctor);
		when(patientRepository.findPatientById(1L)).thenReturn(patient);
		when(patientSearchService.searchDoctorAvailability(2L, "Apollo", "Cardiology", "Hyderabad", date))
				.thenReturn(searchResponse);
		when(notificationLogRepository.save(any(NotificationLog.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		notificationService.sendAutomaticNotificationsForAvailability(availability);

		verify(notificationLogRepository).save(any(NotificationLog.class));
	}

	@Test
	void shouldTriggerAutomaticNotificationForOpenEndedSubscription() {
		LocalDate date = LocalDate.of(2026, 4, 10);
		DoctorAvailability availability = buildDoctorAvailability(10L, 2L, "Dr Ravi", "Cardiology", "Apollo", date,
				LocalTime.of(10, 0), LocalTime.of(12, 0), "available", "admin");
		PatientSubscription subscription = buildPatientSubscription(3L, 1L, 2L, "Apollo", "Cardiology", "Hyderabad",
				null, true);
		Patient patient = buildPatient(1L, "Suresh", "9999999999", "suresh@gmail.com", "Hyderabad", "SMS", true);
		Doctor doctor = buildDoctor(2L, "Dr Ravi", "Cardiology", "Apollo", "Hyderabad");
		PatientSearchResponse searchResponse = new PatientSearchResponse(true, "Requested doctor is available on " + date,
				new DoctorAvailabilityResponseDto(10L, 2L, "Dr Ravi", "Cardiology", "Apollo", null,
						"Hyderabad", null, date, LocalTime.of(10, 0), LocalTime.of(12, 0), "available", null, LocalDateTime.now(), "admin"),
				List.of());

		when(patientSubscriptionRepository.findActiveSubscriptionsForAvailabilityDate(date)).thenReturn(List.of(subscription));
		when(doctorRepository.findDoctorById(2L)).thenReturn(doctor);
		when(patientRepository.findPatientById(1L)).thenReturn(patient);
		when(patientSearchService.searchDoctorAvailability(2L, "Apollo", "Cardiology", "Hyderabad", date))
				.thenReturn(searchResponse);
		when(notificationLogRepository.save(any(NotificationLog.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		notificationService.sendAutomaticNotificationsForAvailability(availability);

		verify(notificationLogRepository).save(any(NotificationLog.class));
	}

	@Test
	void shouldRejectMissingPatientId() {
		NotificationRequest request = new NotificationRequest(null, 1L, null, null, null, LocalDate.of(2026, 4, 10));

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> notificationService.sendAvailabilityNotification(request));

		assertThat(exception.getReason()).isEqualTo("patientId is required");
	}

	@Test
	void shouldMarkNotificationAsReadForOwningPatient() {
		NotificationLog notificationLog = new NotificationLog();
		notificationLog.setId(7L);
		notificationLog.setPatientId(1L);

		when(notificationLogRepository.findNotificationLogById(7L)).thenReturn(notificationLog);
		when(notificationLogRepository.save(any(NotificationLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

		NotificationLog updated = notificationService.markNotificationAsRead(7L);

		verify(ownershipAuthorizationService).requirePatientOwnership(1L);
		assertThat(updated.getReadAt()).isNotNull();
	}

	private Patient buildPatient(Long id, String name, String mobileNumber, String email, String city,
			String notificationType, boolean enabled) {
		Patient patient = new Patient();
		patient.setId(id);
		patient.setPatientName(name);
		patient.setMobileNumber(mobileNumber);
		patient.setEmail(email);
		patient.setCity(city);
		patient.setPreferredNotificationType(notificationType);
		patient.setNotificationEnabled(enabled);
		return patient;
	}

	private Doctor buildDoctor(Long id, String name, String specialization, String hospitalName, String city) {
		Doctor doctor = new Doctor();
		doctor.setId(id);
		doctor.setDoctorName(name);
		doctor.setSpecilazation(specialization);
		doctor.setHospitalName(hospitalName);
		doctor.setCity(city);
		return doctor;
	}

	private DoctorAvailability buildDoctorAvailability(Long id, Long doctorId, String doctorName, String specialization,
			String hospitalName, LocalDate date, LocalTime startTime, LocalTime endTime, String status, String updatedBy) {
		DoctorAvailability availability = new DoctorAvailability();
		availability.setId(id);
		availability.setDoctorId(doctorId);
		availability.setDoctorName(doctorName);
		availability.setSpecilazation(specialization);
		availability.setHospitalName(hospitalName);
		availability.setAvailableDate(date);
		availability.setStartTime(startTime);
		availability.setEndTime(endTime);
		availability.setAvailabilityStatus(status);
		availability.setLastUpdatedTime(LocalDateTime.now());
		availability.setUpdatedBy(updatedBy);
		return availability;
	}

	private PatientSubscription buildPatientSubscription(Long id, Long patientId, Long doctorId, String hospitalName,
			String specialization, String city, LocalDate requiredDate, boolean active) {
		PatientSubscription subscription = new PatientSubscription();
		subscription.setId(id);
		subscription.setPatientId(patientId);
		subscription.setDoctorId(doctorId);
		subscription.setHospitalName(hospitalName);
		subscription.setSpecilazation(specialization);
		subscription.setCity(city);
		subscription.setRequiredDate(requiredDate);
		subscription.setActive(active);
		return subscription;
	}
}
