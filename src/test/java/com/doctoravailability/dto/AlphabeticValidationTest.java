package com.doctoravailability.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

class AlphabeticValidationTest {

	private Validator validator;

	@BeforeEach
	void setUp() {
		LocalValidatorFactoryBean factoryBean = new LocalValidatorFactoryBean();
		factoryBean.afterPropertiesSet();
		validator = factoryBean;
	}

	@Test
	void shouldRejectNumbersInAuthRegisterAlphabeticFields() {
		AuthRegisterRequest request = new AuthRegisterRequest();
		request.setUsername("doctoruser");
		request.setPassword("secret123");
		request.setRole("DOCTOR");
		request.setDoctorName("Dr Ravi2");
		request.setHospitalName("Apollo9");
		request.setPatientName("Patient7");
		request.setCity("Bengaluru3");
		request.setMobileNumber("9876543210");
		request.setEmail("doctor@example.com");
		request.setPreferredNotificationType("EMAIL");

		Set<ConstraintViolation<AuthRegisterRequest>> violations = validator.validate(request);

		assertThat(violations).extracting(ConstraintViolation::getPropertyPath).map(Object::toString)
				.contains("doctorName", "hospitalName", "patientName", "city");
	}

	@Test
	void shouldRejectNumbersInDoctorRequestAlphabeticFields() {
		DoctorRequestDto request = new DoctorRequestDto();
		request.setDoctorName("Doctor1");
		request.setSpecilazation("Cardiology2");
		request.setHospitalName("Apollo3");
		request.setCity("Chennai4");

		Set<ConstraintViolation<DoctorRequestDto>> violations = validator.validate(request);

		assertThat(violations).extracting(ConstraintViolation::getPropertyPath).map(Object::toString)
				.contains("doctorName", "specilazation", "hospitalName", "city");
	}

	@Test
	void shouldRejectNumbersInDoctorAvailabilityAlphabeticFields() {
		DoctorAvailabilityRequestDto request = new DoctorAvailabilityRequestDto();
		request.setDoctorName("Doctor1");
		request.setSpecilazation("Cardiology2");
		request.setHospitalName("Apollo3");
		request.setAvailableDate(LocalDate.now().plusDays(1));
		request.setStartTime(LocalTime.of(10, 0));
		request.setEndTime(LocalTime.of(11, 0));
		request.setAvailabilityStatus("available2");
		request.setUpdatedBy("Admin1");

		Set<ConstraintViolation<DoctorAvailabilityRequestDto>> violations = validator.validate(request);

		assertThat(violations).extracting(ConstraintViolation::getPropertyPath).map(Object::toString)
				.contains("doctorName", "specilazation", "hospitalName", "availabilityStatus", "updatedBy");
	}

	@Test
	void shouldRejectNumbersInHospitalRequestAlphabeticFields() {
		HospitalRequestDto request = new HospitalRequestDto();
		request.setHospitalName("Apollo1");
		request.setAddress("MG Road 12");
		request.setCity("Bengaluru2");

		Set<ConstraintViolation<HospitalRequestDto>> violations = validator.validate(request);

		assertThat(violations).extracting(ConstraintViolation::getPropertyPath).map(Object::toString)
				.contains("hospitalName", "city")
				.doesNotContain("address");
	}

	@Test
	void shouldRejectNumbersInPatientRequestAlphabeticFields() {
		PatientRequestDto request = new PatientRequestDto();
		request.setPatientName("Patient1");
		request.setMobileNumber("9876543210");
		request.setEmail("patient@example.com");
		request.setCity("Mysuru2");
		request.setPreferredNotificationType("SMS");

		Set<ConstraintViolation<PatientRequestDto>> violations = validator.validate(request);

		assertThat(violations).extracting(ConstraintViolation::getPropertyPath).map(Object::toString)
				.contains("patientName", "city");
	}

	@Test
	void shouldRejectNumbersInPatientSubscriptionAlphabeticFields() {
		PatientSubscriptionRequestDto request = new PatientSubscriptionRequestDto();
		request.setPatientId(1L);
		request.setDoctorId(2L);
		request.setHospitalName("Apollo1");
		request.setSpecilazation("Cardiology2");
		request.setCity("Mysuru3");
		request.setRequiredDate(LocalDate.now().plusDays(1));
		request.setActive(true);

		Set<ConstraintViolation<PatientSubscriptionRequestDto>> violations = validator.validate(request);

		assertThat(violations).extracting(ConstraintViolation::getPropertyPath).map(Object::toString)
				.contains("hospitalName", "specilazation", "city");
	}

	@Test
	void shouldRejectNumbersInNotificationAlphabeticFields() {
		NotificationRequest request = new NotificationRequest();
		request.setPatientId(1L);
		request.setDoctorId(2L);
		request.setHospitalName("Apollo1");
		request.setSpecilazation("Cardiology2");
		request.setCity("Mysuru3");
		request.setAvailableDate(LocalDate.now().plusDays(1));

		Set<ConstraintViolation<NotificationRequest>> violations = validator.validate(request);

		assertThat(violations).extracting(ConstraintViolation::getPropertyPath).map(Object::toString)
				.contains("hospitalName", "specilazation", "city");
	}
}
