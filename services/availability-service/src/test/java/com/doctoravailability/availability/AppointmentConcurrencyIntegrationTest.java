package com.doctoravailability.availability;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.availability.dto.AppointmentBookingRequestDto;
import com.doctoravailability.availability.model.DoctorAvailability;
import com.doctoravailability.availability.repo.AppointmentRepository;
import com.doctoravailability.availability.repo.DoctorAvailabilityRepository;
import com.doctoravailability.availability.service.AppointmentService;

@SpringBootTest
@TestPropertySource(properties = {
		"spring.config.import=",
		"eureka.client.enabled=false",
		"spring.datasource.url=jdbc:h2:mem:appointment_concurrency_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.flyway.enabled=false" })
class AppointmentConcurrencyIntegrationTest {

	private static final LocalDate APPOINTMENT_DATE = LocalDate.of(2026, 6, 10);
	private static final LocalTime START_TIME = LocalTime.of(10, 0);
	private static final LocalTime END_TIME = LocalTime.of(10, 30);

	@Autowired
	private AppointmentService appointmentService;

	@Autowired
	private AppointmentRepository appointmentRepository;

	@Autowired
	private DoctorAvailabilityRepository doctorAvailabilityRepository;

	@BeforeEach
	void cleanDatabase() {
		appointmentRepository.deleteAll();
		doctorAvailabilityRepository.deleteAll();
		saveAvailableSlot();
	}

	@Test
	void allowsOnlyOnePatientToBookOverlappingDoctorSlotsConcurrently() throws Exception {
		CountDownLatch startTogether = new CountDownLatch(1);
		var executor = Executors.newFixedThreadPool(2);
		try {
			Future<BookingResult> firstPatient = executor.submit(
					() -> bookAfterSignal(startTogether, 101L, START_TIME, END_TIME));
			Future<BookingResult> secondPatient = executor.submit(
					() -> bookAfterSignal(startTogether, 102L, LocalTime.of(10, 15), LocalTime.of(10, 45)));

			startTogether.countDown();

			List<BookingResult> results = List.of(firstPatient.get(), secondPatient.get());
			assertThat(results).filteredOn(BookingResult::booked).hasSize(1);
			assertThat(results).filteredOn(result -> result.status() == HttpStatus.CONFLICT).hasSize(1);
			assertThat(appointmentRepository.count()).isEqualTo(1);
		}
		finally {
			executor.shutdownNow();
		}
	}

	@Test
	void allowsBackToBackAppointmentsThatDoNotOverlap() {
		appointmentService.bookAppointment(new AppointmentBookingRequestDto(101L, "Patient 101",
				7L, APPOINTMENT_DATE, START_TIME, END_TIME, "First consultation"));
		appointmentService.bookAppointment(new AppointmentBookingRequestDto(102L, "Patient 102",
				7L, APPOINTMENT_DATE, END_TIME, LocalTime.of(11, 0), "Second consultation"));

		assertThat(appointmentRepository.count()).isEqualTo(2);
	}

	private BookingResult bookAfterSignal(CountDownLatch startTogether, Long patientId, LocalTime startTime,
			LocalTime endTime) throws InterruptedException {
		startTogether.await();
		try {
			appointmentService.bookAppointment(new AppointmentBookingRequestDto(patientId, "Patient " + patientId,
					7L, APPOINTMENT_DATE, startTime, endTime, "Need consultation"));
			return new BookingResult(true, HttpStatus.OK);
		}
		catch (ResponseStatusException exception) {
			return new BookingResult(false, HttpStatus.valueOf(exception.getStatusCode().value()));
		}
	}

	private void saveAvailableSlot() {
		DoctorAvailability availability = new DoctorAvailability();
		availability.setDoctorId(7L);
		availability.setDoctorName("Rajeev");
		availability.setSpecilazation("dental");
		availability.setHospitalName("Apollo Central Hospital");
		availability.setAvailableDate(APPOINTMENT_DATE);
		availability.setStartTime(LocalTime.of(9, 0));
		availability.setEndTime(LocalTime.of(17, 0));
		availability.setAvailabilityStatus("available");
		availability.setPatientMessage("Available");
		availability.setLastUpdatedTime(LocalDateTime.now());
		availability.setUpdatedBy("doctor");
		doctorAvailabilityRepository.save(availability);
	}

	private record BookingResult(boolean booked, HttpStatus status) {
	}
}
