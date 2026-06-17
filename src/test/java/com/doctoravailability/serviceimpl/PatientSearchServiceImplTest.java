package com.doctoravailability.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.dto.PatientSearchResponse;
import com.doctoravailability.model.Doctor;
import com.doctoravailability.model.DoctorAvailability;
import com.doctoravailability.repo.DoctorAvailabilityRepository;
import com.doctoravailability.repo.DoctorRepository;
import com.doctoravailability.repo.HospitalRepository;
import com.doctoravailability.service.DoctorPhotoService;

@ExtendWith(MockitoExtension.class)
class PatientSearchServiceImplTest {

	@Mock
	private DoctorRepository doctorRepository;

	@Mock
	private DoctorAvailabilityRepository doctorAvailabilityRepository;

	@Mock
	private HospitalRepository hospitalRepository;

	@Mock
	private DoctorPhotoService doctorPhotoService;

	@InjectMocks
	private PatientSearchServiceImpl patientSearchService;

	@Test
	void shouldReturnAvailableWhenRequestedDoctorHasAvailability() {
		LocalDate date = LocalDate.of(2026, 4, 10);
		Doctor doctor = buildDoctor(1L, "Dr Ravi", "Cardiology", "Apollo", "Hyderabad");
		DoctorAvailability availability = buildDoctorAvailability(11L, 1L, "Dr Ravi", "Cardiology", "Apollo", date,
				LocalTime.of(10, 0), LocalTime.of(12, 0), "available", "admin");

		when(doctorRepository.findDoctorById(1L)).thenReturn(doctor);
		when(doctorAvailabilityRepository.findByDoctorIdAndAvailableDate(1L, date)).thenReturn(List.of(availability));

		PatientSearchResponse response = patientSearchService.searchDoctorAvailability(1L, null, null, null, date);

		assertThat(response.isAvailable()).isTrue();
		assertThat(response.getRequestedDoctorAvailability()).isNotNull();
		assertThat(response.getRecommendations()).isEmpty();
	}

	@Test
	void shouldRecommendAlternateDoctorWhenRequestedOneIsUnavailable() {
		LocalDate date = LocalDate.of(2026, 4, 10);
		Doctor requestedDoctor = buildDoctor(1L, "Dr Ravi", "Cardiology", "Apollo", "Hyderabad");
		Doctor alternateDoctor = buildDoctor(2L, "Dr Meena", "Cardiology", "Apollo", "Hyderabad");
		DoctorAvailability alternateAvailability = buildDoctorAvailability(12L, 2L, "Dr Meena", "Cardiology", "Apollo",
				date, LocalTime.of(11, 0), LocalTime.of(13, 0), "available", "admin");

		when(doctorRepository.findDoctorById(1L)).thenReturn(requestedDoctor);
		DoctorAvailability requestedUnavailable = buildDoctorAvailability(11L, 1L, "Dr Ravi", "Cardiology", "Apollo",
				date, LocalTime.of(10, 0), LocalTime.of(13, 0), "unavailable", "admin");

		when(doctorAvailabilityRepository.findByDoctorIdAndAvailableDate(1L, date))
				.thenReturn(List.of(requestedUnavailable));
		when(doctorRepository.findByHospitalNameAndSpecilazation("Apollo", "Cardiology"))
				.thenReturn(List.of(requestedDoctor, alternateDoctor));
		when(doctorAvailabilityRepository.findByDoctorIdAndAvailableDate(2L, date)).thenReturn(List.of(alternateAvailability));
		when(hospitalRepository.findByHospitalNameContainingIgnoreCaseOrderByHospitalNameAsc("Apollo"))
				.thenReturn(List.of());

		PatientSearchResponse response = patientSearchService.searchDoctorAvailability(1L, null, null, null, date);

		assertThat(response.isAvailable()).isFalse();
		assertThat(response.getRequestedDoctorAvailability()).isNull();
		assertThat(response.getRecommendations()).hasSize(1);
		assertThat(response.getRecommendations().get(0).getDoctorName()).isEqualTo("Dr Meena");
	}

	@Test
	void shouldReturnDefaultAvailabilityWhenNoDateSpecificOverrideExists() {
		LocalDate monday = LocalDate.of(2026, 4, 13);
		Doctor doctor = buildDoctor(1L, "Dr Ravi", "Cardiology", "Apollo", "Hyderabad");

		when(doctorRepository.findDoctorById(1L)).thenReturn(doctor);
		when(doctorAvailabilityRepository.findByDoctorIdAndAvailableDate(1L, monday)).thenReturn(List.of());

		PatientSearchResponse response = patientSearchService.searchDoctorAvailability(1L, null, null, null, monday);

		assertThat(response.isAvailable()).isTrue();
		assertThat(response.getRequestedDoctorAvailability().getStartTime()).isEqualTo(LocalTime.of(10, 0));
		assertThat(response.getRequestedDoctorAvailability().getEndTime()).isEqualTo(LocalTime.of(17, 0));
	}

	@Test
	void shouldLetDateSpecificUnavailableOverrideWeeklySchedule() {
		LocalDate monday = LocalDate.of(2026, 4, 13);
		Doctor doctor = buildDoctor(1L, "Dr Ravi", "Cardiology", "Apollo", "Hyderabad");
		DoctorAvailability leave = buildDoctorAvailability(11L, 1L, "Dr Ravi", "Cardiology", "Apollo", monday,
				LocalTime.of(10, 0), LocalTime.of(17, 0), "unavailable", "admin");

		when(doctorRepository.findDoctorById(1L)).thenReturn(doctor);
		when(doctorAvailabilityRepository.findByDoctorIdAndAvailableDate(1L, monday)).thenReturn(List.of(leave));
		when(doctorRepository.findByHospitalNameAndSpecilazation("Apollo", "Cardiology")).thenReturn(List.of(doctor));

		PatientSearchResponse response = patientSearchService.searchDoctorAvailability(1L, null, null, null, monday);

		assertThat(response.isAvailable()).isFalse();
		assertThat(response.getRequestedDoctorAvailability()).isNull();
		assertThat(response.getRecommendations()).isEmpty();
	}

	@Test
	void shouldRejectMissingAvailableDate() {
		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> patientSearchService.searchDoctorAvailability(1L, null, null, null, null));

		assertThat(exception.getReason()).isEqualTo("availableDate is required");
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

}
