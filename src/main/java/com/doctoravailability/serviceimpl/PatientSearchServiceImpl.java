package com.doctoravailability.serviceimpl;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.dto.DoctorRecommendationDto;
import com.doctoravailability.dto.DoctorAvailabilityResponseDto;
import com.doctoravailability.dto.DoctorResponseDto;
import com.doctoravailability.dto.HospitalResponseDto;
import com.doctoravailability.dto.PatientSearchResponse;
import com.doctoravailability.mapper.ApiMapper;
import com.doctoravailability.model.Doctor;
import com.doctoravailability.model.DoctorAvailability;
import com.doctoravailability.repo.DoctorAvailabilityRepository;
import com.doctoravailability.repo.DoctorRepository;
import com.doctoravailability.repo.HospitalRepository;
import com.doctoravailability.service.DoctorPhotoService;
import com.doctoravailability.service.PatientSearchService;

@Service
public class PatientSearchServiceImpl implements PatientSearchService {

	@Autowired
	private DoctorRepository doctorRepository;

	@Autowired
	private DoctorAvailabilityRepository doctorAvailabilityRepository;

	@Autowired
	private HospitalRepository hospitalRepository;

	@Autowired
	private DoctorPhotoService doctorPhotoService;

	@Override
	public PatientSearchResponse searchDoctorAvailability(Long doctorId, String hospitalName, String specilazation,
			String city, LocalDate availableDate) {
		if (availableDate == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "availableDate is required");
		}

		Doctor requestedDoctor = null;
		if (doctorId != null) {
			requestedDoctor = doctorRepository.findDoctorById(doctorId);
			if (requestedDoctor == null) {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found with id: " + doctorId);
			}
			hospitalName = requestedDoctor.getHospitalName();
			specilazation = requestedDoctor.getSpecilazation();
			city = requestedDoctor.getCity();
		}

		if (doctorId == null && (hospitalName == null || hospitalName.isBlank())
				&& (specilazation == null || specilazation.isBlank())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Search by doctor name or hospital name before checking availability");
		}

		if (doctorId != null) {
			ResolvedAvailability requestedAvailability = resolveAvailabilityForDoctor(requestedDoctor, availableDate);
			if (requestedAvailability != null) {
				DoctorAvailabilityResponseDto availabilityResponse = requestedAvailability.toResponse();
				availabilityResponse.setHospitalAddress(resolveHospitalAddress(requestedDoctor));
				availabilityResponse.setCity(requestedDoctor.getCity());
				availabilityResponse.setDoctorPhotoUrl(ApiMapper.toDoctorPhotoUrl(requestedDoctor.getId()));
				return new PatientSearchResponse(true,
						buildAvailabilityMessage("Requested doctor is available on " + availableDate, requestedAvailability),
						availabilityResponse,
						Collections.emptyList());
			}
		}

		List<DoctorRecommendationDto> recommendations = new ArrayList<>();
		if (hospitalName != null && !hospitalName.isBlank()) {
			String selectedHospitalName = hospitalName.trim();
			List<Doctor> hospitalDoctors = (specilazation != null && !specilazation.isBlank())
					? doctorRepository.findByHospitalNameAndSpecilazation(selectedHospitalName, specilazation.trim())
					: doctorRepository.findByHospitalNameContainingIgnoreCase(selectedHospitalName);
			if (hospitalDoctors.isEmpty() && specilazation != null && !specilazation.isBlank()) {
				hospitalDoctors = doctorRepository.findByHospitalNameContainingIgnoreCaseAndSpecilazationIgnoreCase(
						selectedHospitalName, specilazation.trim());
			}
			recommendations.addAll(findAvailableRecommendations(hospitalDoctors, doctorId, availableDate));
		}

		if (recommendations.isEmpty() && city != null && !city.isBlank()
				&& specilazation != null && !specilazation.isBlank()) {
			recommendations.addAll(findAvailableRecommendations(
					doctorRepository.findByCityIgnoreCaseAndSpecilazationIgnoreCase(city.trim(), specilazation.trim()),
					doctorId, availableDate));
		}

		if (recommendations.isEmpty() && doctorId == null && specilazation != null && !specilazation.isBlank()) {
			recommendations.addAll(findAvailableRecommendations(
					doctorRepository.findBySpecilazationIgnoreCase(specilazation.trim()), null, availableDate));
		}

		if (recommendations.isEmpty() && doctorId == null && city != null && !city.isBlank()) {
			recommendations.addAll(
					findAvailableRecommendations(doctorRepository.findByCityIgnoreCase(city.trim()), null, availableDate));
		}

		if (doctorId == null && !recommendations.isEmpty()) {
			return new PatientSearchResponse(true,
					buildFoundMessage(hospitalName, specilazation, availableDate),
					null,
					recommendations);
		}

		if (!recommendations.isEmpty()) {
			return new PatientSearchResponse(false,
					"The selected doctor is not available on " + availableDate
							+ ". These alternate doctors are available.",
					null,
					recommendations);
		}

		return new PatientSearchResponse(false,
				buildNotFoundMessage(hospitalName, specilazation, availableDate),
				null,
				Collections.emptyList());
	}

	@Override
	public List<DoctorResponseDto> searchDoctorsByName(String doctorName) {
		if (doctorName == null || doctorName.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "doctorName is required");
		}

		return doctorRepository.findByDoctorNameContainingIgnoreCaseOrderByDoctorNameAsc(doctorName.trim()).stream()
				.map(ApiMapper::toDoctorResponse).collect(Collectors.toList());
	}

	@Override
	public List<HospitalResponseDto> searchHospitalsByName(String hospitalName) {
		if (hospitalName == null || hospitalName.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "hospitalName is required");
		}

		return hospitalRepository.findByHospitalNameContainingIgnoreCaseOrderByHospitalNameAsc(hospitalName.trim())
				.stream().map(ApiMapper::toHospitalResponse).collect(Collectors.toList());
	}

	@Override
	public List<DoctorResponseDto> searchDoctorsByHospitalName(String hospitalName) {
		if (hospitalName == null || hospitalName.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "hospitalName is required");
		}

		return doctorRepository.findByHospitalNameContainingIgnoreCase(hospitalName.trim()).stream()
				.map(ApiMapper::toDoctorResponse).collect(Collectors.toList());
	}

	@Override
	public List<String> searchSpecializations(String specialization) {
		if (specialization == null || specialization.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "specialization is required");
		}
		return doctorRepository.findDistinctSpecializationsContaining(specialization.trim());
	}

	@Override
	public List<String> searchCities(String city) {
		if (city == null || city.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "city is required");
		}
		return doctorRepository.findDistinctCitiesContaining(city.trim());
	}

	private List<DoctorRecommendationDto> findAvailableRecommendations(List<Doctor> doctors, Long requestedDoctorId,
			LocalDate availableDate) {
		Map<Long, DoctorRecommendationDto> recommendations = new LinkedHashMap<>();
		for (Doctor doctor : doctors) {
			if (requestedDoctorId != null && requestedDoctorId.equals(doctor.getId())) {
				continue;
			}

			ResolvedAvailability availability = resolveAvailabilityForDoctor(doctor, availableDate);
			if (availability != null) {
				String hospitalAddress = resolveHospitalAddress(doctor);
				recommendations.putIfAbsent(doctor.getId(),
						new DoctorRecommendationDto(doctor.getId(), doctor.getDoctorName(), doctor.getSpecilazation(),
								doctor.getHospitalName(), hospitalAddress, doctor.getCity(),
								ApiMapper.toDoctorPhotoUrl(doctor.getId()), availability.availableDate(),
								availability.startTime(), availability.endTime(),
								availability.availabilityStatus(), availability.patientMessage(),
								availability.lastUpdatedTime()));
			}
		}
		return new ArrayList<>(recommendations.values());
	}

	@Override
	public org.springframework.core.io.Resource loadDoctorPhoto(Long doctorId) throws IOException {
		return doctorPhotoService.loadDoctorPhoto(doctorId);
	}

	@Override
	public String getDoctorPhotoFileName(Long doctorId) {
		return doctorPhotoService.getDoctorPhotoFileName(doctorId);
	}

	private String resolveHospitalAddress(Doctor doctor) {
		if (doctor.getHospital() != null && doctor.getHospital().getAddress() != null) {
			return doctor.getHospital().getAddress();
		}
		if (doctor.getHospitalId() != null) {
			return hospitalRepository.findById(doctor.getHospitalId()).map(hospital -> hospital.getAddress()).orElse(null);
		}
		if (doctor.getHospitalName() == null || doctor.getHospitalName().isBlank()) {
			return null;
		}
		HospitalResponseDto hospital = hospitalRepository.findByHospitalNameContainingIgnoreCaseOrderByHospitalNameAsc(
				doctor.getHospitalName()).stream().map(ApiMapper::toHospitalResponse).findFirst().orElse(null);
		return hospital != null ? hospital.getAddress() : null;
	}

	private String buildAvailabilityMessage(String baseMessage, ResolvedAvailability availability) {
		if (availability.patientMessage() == null || availability.patientMessage().isBlank()) {
			return baseMessage;
		}
		return baseMessage + ". Message from doctor: " + availability.patientMessage();
	}

	private String buildFoundMessage(String hospitalName, String specilazation, LocalDate availableDate) {
		if (hospitalName != null && !hospitalName.isBlank() && (specilazation == null || specilazation.isBlank())) {
			return "Available doctors found at " + hospitalName + " on " + availableDate;
		}
		return "Available doctors found for " + specilazation + " on " + availableDate;
	}

	private String buildNotFoundMessage(String hospitalName, String specilazation, LocalDate availableDate) {
		if (hospitalName != null && !hospitalName.isBlank() && (specilazation == null || specilazation.isBlank())) {
			return "No matching doctor is available at " + hospitalName + " on " + availableDate;
		}
		if (specilazation != null && !specilazation.isBlank()) {
			return "No matching doctor is available for " + specilazation + " on " + availableDate;
		}
		return "No matching doctor found for the selected search on " + availableDate;
	}

	private ResolvedAvailability resolveAvailabilityForDoctor(Doctor doctor, LocalDate availableDate) {
		List<DoctorAvailability> dateOverrides = doctorAvailabilityRepository
				.findByDoctorIdAndAvailableDate(doctor.getId(), availableDate);
		if (!dateOverrides.isEmpty()) {
			return dateOverrides.stream()
					.filter(availability -> "available".equalsIgnoreCase(availability.getAvailabilityStatus()))
					.findFirst()
					.map(availability -> ResolvedAvailability.fromDateOverride(availability, doctor))
					.orElse(null);
		}

		return ResolvedAvailability.defaultAvailable(doctor, availableDate);
	}

	private record ResolvedAvailability(Long id, Long doctorId, String doctorName, String specilazation,
			String hospitalName, LocalDate availableDate, java.time.LocalTime startTime, java.time.LocalTime endTime,
			String availabilityStatus, String patientMessage, LocalDateTime lastUpdatedTime, String updatedBy) {

		private static ResolvedAvailability fromDateOverride(DoctorAvailability availability, Doctor doctor) {
			return new ResolvedAvailability(availability.getId(), availability.getDoctorId(), availability.getDoctorName(),
					availability.getSpecilazation(), availability.getHospitalName(), availability.getAvailableDate(),
					availability.getStartTime(), availability.getEndTime(), availability.getAvailabilityStatus(),
					availability.getPatientMessage(), availability.getLastUpdatedTime(), availability.getUpdatedBy());
		}

		private static ResolvedAvailability defaultAvailable(Doctor doctor, LocalDate availableDate) {
			return new ResolvedAvailability(null, doctor.getId(), doctor.getDoctorName(), doctor.getSpecilazation(),
					doctor.getHospitalName(), availableDate, LocalTime.of(10, 0), LocalTime.of(17, 0), "available",
					"Doctor is available for this day.", null, "system");
		}

		private DoctorAvailabilityResponseDto toResponse() {
			return new DoctorAvailabilityResponseDto(id, doctorId, doctorName, specilazation, hospitalName, null, null,
					ApiMapper.toDoctorPhotoUrl(doctorId), availableDate, startTime, endTime, availabilityStatus,
					patientMessage, lastUpdatedTime, updatedBy);
		}
	}
}
