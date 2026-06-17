package com.doctoravailability.patient.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.patient.RequestCorrelationFilter;
import com.doctoravailability.patient.client.AvailabilityServiceDtos;
import com.doctoravailability.patient.client.DoctorPhotoClient;
import com.doctoravailability.patient.client.ResilientPatientReadClient;
import com.doctoravailability.patient.client.DoctorServiceDtos.DoctorResponseDto;
import com.doctoravailability.patient.client.DoctorServiceDtos.HospitalResponseDto;
import com.doctoravailability.patient.dto.DoctorAvailabilityResponseDto;
import com.doctoravailability.patient.dto.DoctorRecommendationDto;
import com.doctoravailability.patient.dto.PatientSearchResponse;

@Service
public class PatientSearchServiceImpl implements PatientSearchService {

	private final ResilientPatientReadClient readClient;
	private final DoctorPhotoClient doctorPhotoClient;

	public PatientSearchServiceImpl(ResilientPatientReadClient readClient, DoctorPhotoClient doctorPhotoClient) {
		this.readClient = readClient;
		this.doctorPhotoClient = doctorPhotoClient;
	}

	@Override
	public PatientSearchResponse searchDoctorAvailability(Long doctorId, String hospitalName, String specilazation,
			String city, LocalDate availableDate) {
		if (availableDate == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "availableDate is required");
		}

		DoctorResponseDto requestedDoctor = null;
		if (doctorId != null) {
			requestedDoctor = readClient.findDoctorById(currentRequestId(), doctorId);
			if (requestedDoctor == null) {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found with id: " + doctorId);
			}
			hospitalName = requestedDoctor.hospitalName();
			specilazation = requestedDoctor.specilazation();
			city = requestedDoctor.city();
		}

		if (doctorId == null && isBlank(hospitalName) && isBlank(specilazation)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Search by doctor name or hospital name before checking availability");
		}

		if (requestedDoctor != null) {
			AvailabilityServiceDtos.DoctorAvailabilityResponseDto requestedAvailability = readClient
					.findAvailabilityByDoctorId(currentRequestId(), requestedDoctor.id(), availableDate.toString());
			if (requestedAvailability != null) {
				String hospitalAddress = resolveHospitalAddress(requestedDoctor);
				return new PatientSearchResponse(true,
						buildAvailabilityMessage("Requested doctor is available on " + availableDate,
								requestedAvailability.patientMessage()),
						toRequestedAvailability(requestedAvailability, requestedDoctor, hospitalAddress),
						Collections.emptyList());
			}
		}

		List<DoctorRecommendationDto> recommendations = new ArrayList<>();
		if (!isBlank(hospitalName)) {
			List<DoctorResponseDto> hospitalDoctors = readClient.searchDoctorsByHospitalName(currentRequestId(),
					hospitalName.trim());
			if (!isBlank(specilazation)) {
				String normalizedSpecialization = specilazation.trim();
				hospitalDoctors = hospitalDoctors.stream()
						.filter(doctor -> normalizedSpecialization.equalsIgnoreCase(doctor.specilazation())).toList();
			}
			recommendations.addAll(findAvailableRecommendations(hospitalDoctors, doctorId, availableDate));
		}

		if (recommendations.isEmpty() && !isBlank(city) && !isBlank(specilazation)) {
			recommendations.addAll(
					findAvailableRecommendations(readClient.findDoctors(specilazation.trim(), city.trim(), null, 100),
							doctorId, availableDate));
		}

		if (recommendations.isEmpty() && doctorId == null && !isBlank(specilazation)) {
			recommendations.addAll(findAvailableRecommendations(
					readClient.findDoctors(specilazation.trim(), null, null, 100), null, availableDate));
		}

		if (recommendations.isEmpty() && doctorId == null && !isBlank(city)) {
			recommendations.addAll(
					findAvailableRecommendations(readClient.findDoctors(null, city.trim(), null, 100), null, availableDate));
		}

		if (doctorId == null && !recommendations.isEmpty()) {
			return new PatientSearchResponse(true, buildFoundMessage(hospitalName, specilazation, availableDate), null,
					recommendations);
		}

		if (!recommendations.isEmpty()) {
			return new PatientSearchResponse(false,
					"The selected doctor is not available on " + availableDate + ". These alternate doctors are available.",
					null, recommendations);
		}

		return new PatientSearchResponse(false, buildNotFoundMessage(hospitalName, specilazation, availableDate), null,
				Collections.emptyList());
	}

	@Override
	public List<DoctorResponseDto> searchDoctorsByName(String doctorName) {
		return readClient.searchDoctorsByName(currentRequestId(), doctorName);
	}

	@Override
	public List<DoctorResponseDto> searchDoctorsByHospitalName(String hospitalName) {
		return readClient.searchDoctorsByHospitalName(currentRequestId(), hospitalName);
	}

	@Override
	public List<HospitalResponseDto> searchHospitalsByName(String hospitalName) {
		return readClient.searchHospitalsByName(currentRequestId(), hospitalName);
	}

	@Override
	public List<String> searchSpecializations(String specialization) {
		return readClient.searchSpecializations(currentRequestId(), specialization);
	}

	@Override
	public List<String> searchCities(String city) {
		return readClient.searchCities(currentRequestId(), city);
	}

	@Override
	public ResponseEntity<byte[]> loadDoctorPhoto(Long doctorId) {
		return doctorPhotoClient.loadDoctorPhoto(doctorId);
	}

	private List<DoctorRecommendationDto> findAvailableRecommendations(List<DoctorResponseDto> doctors, Long requestedDoctorId,
			LocalDate availableDate) {
		List<DoctorResponseDto> filteredDoctors = doctors.stream()
				.filter(doctor -> requestedDoctorId == null || !requestedDoctorId.equals(doctor.id()))
				.toList();
		List<Long> doctorIds = filteredDoctors.stream().map(DoctorResponseDto::id).toList();
		Map<Long, AvailabilityServiceDtos.DoctorAvailabilityResponseDto> availableMap = readClient
				.findAvailableByDoctorIds(currentRequestId(), new AvailabilityServiceDtos.AvailabilitySearchRequest(doctorIds,
						availableDate));
		Map<Long, DoctorRecommendationDto> recommendations = new LinkedHashMap<>();
		for (DoctorResponseDto doctor : filteredDoctors) {
			AvailabilityServiceDtos.DoctorAvailabilityResponseDto availability = availableMap.get(doctor.id());
			if (availability == null) {
				continue;
			}
			recommendations.putIfAbsent(doctor.id(), new DoctorRecommendationDto(doctor.id(), doctor.doctorName(),
					doctor.specilazation(), doctor.hospitalName(), resolveHospitalAddress(doctor), doctor.city(),
					buildPatientPhotoUrl(doctor.id()), availability.availableDate(), availability.startTime(),
					availability.endTime(), availability.availabilityStatus(), availability.patientMessage(),
					availability.lastUpdatedTime()));
		}
		return new ArrayList<>(recommendations.values());
	}

	private DoctorAvailabilityResponseDto toRequestedAvailability(
			AvailabilityServiceDtos.DoctorAvailabilityResponseDto availability,
			DoctorResponseDto doctor,
			String hospitalAddress) {
		return new DoctorAvailabilityResponseDto(availability.id(), doctor.id(), doctor.doctorName(), doctor.specilazation(),
				doctor.hospitalName(), hospitalAddress, doctor.city(), buildPatientPhotoUrl(doctor.id()),
				availability.availableDate(), availability.startTime(), availability.endTime(),
				availability.availabilityStatus(), availability.patientMessage(), availability.lastUpdatedTime(),
				availability.updatedBy());
	}

	private String resolveHospitalAddress(DoctorResponseDto doctor) {
		if (!isBlank(doctor.hospitalName())) {
			List<HospitalResponseDto> hospitals = readClient.searchHospitalsByName(currentRequestId(),
					doctor.hospitalName());
			if (!hospitals.isEmpty()) {
				return hospitals.get(0).address();
			}
		}
		return null;
	}

	private String buildAvailabilityMessage(String baseMessage, String patientMessage) {
		if (isBlank(patientMessage)) {
			return baseMessage;
		}
		return baseMessage + ". Message from doctor: " + patientMessage;
	}

	private String buildFoundMessage(String hospitalName, String specilazation, LocalDate availableDate) {
		if (!isBlank(hospitalName) && isBlank(specilazation)) {
			return "Available doctors found at " + hospitalName + " on " + availableDate;
		}
		return "Available doctors found for " + specilazation + " on " + availableDate;
	}

	private String buildNotFoundMessage(String hospitalName, String specilazation, LocalDate availableDate) {
		if (!isBlank(hospitalName) && isBlank(specilazation)) {
			return "No matching doctor is available at " + hospitalName + " on " + availableDate;
		}
		if (!isBlank(specilazation)) {
			return "No matching doctor is available for " + specilazation + " on " + availableDate;
		}
		return "No matching doctor found for the selected search on " + availableDate;
	}

	private String buildPatientPhotoUrl(Long doctorId) {
		return "/patient/doctors/" + doctorId + "/photo";
	}

	private boolean isBlank(String value) {
		return value == null || value.isBlank();
	}

	private String currentRequestId() {
		String requestId = RequestCorrelationFilter.currentRequestId();
		return requestId == null ? "" : requestId;
	}
}
