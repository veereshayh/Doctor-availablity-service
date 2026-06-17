package com.doctoravailability.availability.service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.availability.RequestCorrelationFilter;
import com.doctoravailability.availability.client.DoctorServiceClient;
import com.doctoravailability.availability.client.DoctorServiceClient.DoctorResponseDto;
import com.doctoravailability.availability.client.NotificationServiceClient;
import com.doctoravailability.availability.client.NotificationServiceClient.AvailabilityPublishedEvent;
import com.doctoravailability.availability.dto.DoctorAvailabilityRequestDto;
import com.doctoravailability.availability.model.DoctorAvailability;
import com.doctoravailability.availability.repo.DoctorAvailabilityRepository;

@Service
public class DoctorAvailabilityServiceImpl implements DoctorAvailabilityService {

	private final DoctorAvailabilityRepository doctorAvailabilityRepository;
	private final DoctorServiceClient doctorServiceClient;
	private final NotificationServiceClient notificationServiceClient;

	public DoctorAvailabilityServiceImpl(DoctorAvailabilityRepository doctorAvailabilityRepository,
			DoctorServiceClient doctorServiceClient, NotificationServiceClient notificationServiceClient) {
		this.doctorAvailabilityRepository = doctorAvailabilityRepository;
		this.doctorServiceClient = doctorServiceClient;
		this.notificationServiceClient = notificationServiceClient;
	}

	@Override
	public Page<DoctorAvailability> findAllDoctorAvailability(java.time.LocalDate availableDate, String availabilityStatus,
			Pageable pageable) {
		if (availableDate != null || (availabilityStatus != null && !availabilityStatus.isBlank())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Use /doctoravailability/doctor/{doctorId} for filtered doctor-specific availability");
		}
		return doctorAvailabilityRepository.findAll(pageable);
	}

	@Override
	public DoctorAvailability addDoctorAvailability(DoctorAvailabilityRequestDto doctorAvailabilityRequestDto) {
		DoctorAvailability doctorAvailability = new DoctorAvailability();
		applyAvailabilityDetails(doctorAvailability, doctorAvailabilityRequestDto);
		DoctorAvailability savedAvailability = doctorAvailabilityRepository.save(doctorAvailability);
		publishAvailabilityNotification(savedAvailability);
		return savedAvailability;
	}

	@Override
	public DoctorAvailability findDoctorAvailabilityById(Long id) {
		DoctorAvailability doctorAvailability = doctorAvailabilityRepository.findDoctorAvailabilityById(id);
		if (doctorAvailability == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor availability not found with id: " + id);
		}
		return doctorAvailability;
	}

	@Override
	public Page<DoctorAvailability> findDoctorAvailabilityByDoctorId(Long doctorId, java.time.LocalDate availableDate,
			String availabilityStatus, Pageable pageable) {
		return findByFilters(doctorId, availableDate, availabilityStatus, pageable);
	}

	@Override
	public DoctorAvailability updateDoctorAvailability(Long id, DoctorAvailabilityRequestDto doctorAvailabilityRequestDto) {
		DoctorAvailability existingAvailability = doctorAvailabilityRepository.findDoctorAvailabilityById(id);
		if (existingAvailability == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor availability not found with id: " + id);
		}
		applyAvailabilityDetails(existingAvailability, doctorAvailabilityRequestDto);
		DoctorAvailability savedAvailability = doctorAvailabilityRepository.save(existingAvailability);
		publishAvailabilityNotification(savedAvailability);
		return savedAvailability;
	}

	@Override
	public void deleteDoctorAvailability(Long id) {
		DoctorAvailability existingAvailability = doctorAvailabilityRepository.findDoctorAvailabilityById(id);
		if (existingAvailability == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor availability not found with id: " + id);
		}
		doctorAvailabilityRepository.deleteById(id);
	}

	private void applyAvailabilityDetails(DoctorAvailability doctorAvailability,
			DoctorAvailabilityRequestDto doctorAvailabilityRequestDto) {
		Long doctorId = doctorAvailabilityRequestDto.getDoctorId() != null ? doctorAvailabilityRequestDto.getDoctorId()
				: doctorAvailability.getDoctorId();
		if (doctorId == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "doctorId is required");
		}
		DoctorResponseDto doctor = doctorServiceClient.findDoctorById(currentRequestId(), doctorId);
		if (doctor == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found with id: " + doctorId);
		}
		doctorAvailability.setDoctorId(doctor.id());
		doctorAvailability.setDoctorName(doctor.doctorName());
		doctorAvailability.setSpecilazation(doctor.specilazation());
		doctorAvailability.setHospitalName(doctor.hospitalName());
		doctorAvailability.setAvailableDate(doctorAvailabilityRequestDto.getAvailableDate());
		doctorAvailability.setStartTime(doctorAvailabilityRequestDto.getStartTime());
		doctorAvailability.setEndTime(doctorAvailabilityRequestDto.getEndTime());
		doctorAvailability.setUpdatedBy(resolveUpdatedBy(doctorAvailabilityRequestDto.getUpdatedBy(), doctor.doctorName()));
		doctorAvailability.setPatientMessage(doctorAvailabilityRequestDto.getPatientMessage());
		doctorAvailability.setAvailabilityStatus(normalizeAvailabilityStatus(doctorAvailabilityRequestDto.getAvailabilityStatus()));
		doctorAvailability.setLastUpdatedTime(LocalDateTime.now());
	}

	private String resolveUpdatedBy(String updatedBy, String doctorName) {
		if (updatedBy != null && !updatedBy.isBlank()) {
			return updatedBy.trim();
		}
		return doctorName != null && !doctorName.isBlank() ? doctorName : "doctor";
	}

	private String normalizeAvailabilityStatus(String availabilityStatus) {
		if (availabilityStatus == null || availabilityStatus.isBlank()) {
			return "available";
		}
		return availabilityStatus.trim().toLowerCase();
	}

	private void publishAvailabilityNotification(DoctorAvailability availability) {
		DoctorResponseDto doctor = doctorServiceClient.findDoctorById(currentRequestId(), availability.getDoctorId());
		notificationServiceClient.publishAvailabilityUpdate(currentRequestId(),
				new AvailabilityPublishedEvent(availability.getDoctorId(), availability.getDoctorName(),
						availability.getSpecilazation(), availability.getHospitalName(), doctor != null ? doctor.city() : null,
						availability.getAvailableDate(), availability.getStartTime(), availability.getEndTime(),
						availability.getAvailabilityStatus(), availability.getPatientMessage()));
	}

	private Page<DoctorAvailability> findByFilters(Long doctorId, java.time.LocalDate availableDate, String availabilityStatus,
			Pageable pageable) {
		String normalizedStatus = availabilityStatus == null || availabilityStatus.isBlank() ? null
				: availabilityStatus.trim().toLowerCase();
		if (availableDate != null && normalizedStatus != null) {
			return doctorAvailabilityRepository.findByDoctorIdAndAvailableDateAndAvailabilityStatusIgnoreCase(doctorId,
					availableDate, normalizedStatus, pageable);
		}
		if (availableDate != null) {
			return doctorAvailabilityRepository.findByDoctorIdAndAvailableDate(doctorId, availableDate, pageable);
		}
		if (normalizedStatus != null) {
			return doctorAvailabilityRepository.findByDoctorIdAndAvailabilityStatusIgnoreCase(doctorId, normalizedStatus,
					pageable);
		}
		return doctorAvailabilityRepository.findByDoctorId(doctorId, pageable);
	}

	private String currentRequestId() {
		String requestId = RequestCorrelationFilter.currentRequestId();
		return requestId == null ? "" : requestId;
	}
}
