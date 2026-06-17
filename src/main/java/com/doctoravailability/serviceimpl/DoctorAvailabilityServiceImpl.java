package com.doctoravailability.serviceimpl;

import java.time.LocalDateTime;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.dto.DoctorAvailabilityRequestDto;
import com.doctoravailability.model.Doctor;
import com.doctoravailability.model.DoctorAvailability;
import com.doctoravailability.repo.DoctorAvailabilityRepository;
import com.doctoravailability.repo.DoctorRepository;
import com.doctoravailability.security.OwnershipAuthorizationService;
import com.doctoravailability.service.DoctorAvailabilityService;
import com.doctoravailability.service.NotificationService;

@Service
public class DoctorAvailabilityServiceImpl implements DoctorAvailabilityService {

	@Autowired
	private DoctorAvailabilityRepository doctorAvailabilityRepository;

	@Autowired
	private DoctorRepository doctorRepository;

	@Autowired
	private NotificationService notificationService;

	@Autowired
	private OwnershipAuthorizationService ownershipAuthorizationService;

	@Override
	public Page<DoctorAvailability> findAllDoctorAvailability(java.time.LocalDate availableDate, String availabilityStatus,
			Pageable pageable) {
		Long currentDoctorId = ownershipAuthorizationService.requireCurrentUserDoctorId();
		return findByFilters(currentDoctorId, availableDate, availabilityStatus, pageable);
	}

	@Override
	public DoctorAvailability addDoctorAvailability(DoctorAvailabilityRequestDto doctorAvailabilityRequestDto) {
		ownershipAuthorizationService.requireVerifiedDoctorAccess();
		Doctor currentDoctor = requireCurrentDoctor();
		DoctorAvailability doctorAvailability = new DoctorAvailability();
		doctorAvailability.setDoctorId(currentDoctor.getId());
		doctorAvailability.setDoctorName(currentDoctor.getDoctorName());
		doctorAvailability.setSpecilazation(currentDoctor.getSpecilazation());
		doctorAvailability.setHospitalName(currentDoctor.getHospitalName());
		doctorAvailability.setAvailableDate(doctorAvailabilityRequestDto.getAvailableDate());
		doctorAvailability.setStartTime(doctorAvailabilityRequestDto.getStartTime());
		doctorAvailability.setEndTime(doctorAvailabilityRequestDto.getEndTime());
		doctorAvailability.setUpdatedBy(ownershipAuthorizationService.getCurrentAuthUser().getUsername());
		doctorAvailability.setPatientMessage(doctorAvailabilityRequestDto.getPatientMessage());
		doctorAvailability.setAvailabilityStatus(normalizeAvailabilityStatus(doctorAvailabilityRequestDto.getAvailabilityStatus()));
		doctorAvailability.setLastUpdatedTime(LocalDateTime.now());
		DoctorAvailability savedAvailability = doctorAvailabilityRepository.save(doctorAvailability);
		notificationService.sendAutomaticNotificationsForAvailability(savedAvailability);
		return savedAvailability;
	}

	@Override
	public DoctorAvailability findDoctorAvailabilityById(Long id) {
		DoctorAvailability doctorAvailability = doctorAvailabilityRepository.findDoctorAvailabilityById(id);
		if (doctorAvailability == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor availability not found with id: " + id);
		}
		ownershipAuthorizationService.requireDoctorOwnership(doctorAvailability.getDoctorId());
		return doctorAvailability;
	}

	@Override
	public Page<DoctorAvailability> findDoctorAvailabilityByDoctorId(Long doctorId, java.time.LocalDate availableDate,
			String availabilityStatus, Pageable pageable) {
		ownershipAuthorizationService.requireDoctorOwnership(doctorId);
		return findByFilters(doctorId, availableDate, availabilityStatus, pageable);
	}

	@Override
	public DoctorAvailability updateDoctorAvailability(Long id, DoctorAvailabilityRequestDto doctorAvailabilityRequestDto) {
		ownershipAuthorizationService.requireVerifiedDoctorAccess();
		DoctorAvailability existingAvailability = doctorAvailabilityRepository.findDoctorAvailabilityById(id);
		if (existingAvailability == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor availability not found with id: " + id);
		}
		ownershipAuthorizationService.requireDoctorOwnership(existingAvailability.getDoctorId());
		Doctor currentDoctor = requireCurrentDoctor();

		existingAvailability.setDoctorId(currentDoctor.getId());
		existingAvailability.setDoctorName(currentDoctor.getDoctorName());
		existingAvailability.setSpecilazation(currentDoctor.getSpecilazation());
		existingAvailability.setHospitalName(currentDoctor.getHospitalName());
		existingAvailability.setAvailableDate(doctorAvailabilityRequestDto.getAvailableDate());
		existingAvailability.setStartTime(doctorAvailabilityRequestDto.getStartTime());
		existingAvailability.setEndTime(doctorAvailabilityRequestDto.getEndTime());
		existingAvailability
				.setAvailabilityStatus(normalizeAvailabilityStatus(doctorAvailabilityRequestDto.getAvailabilityStatus()));
		existingAvailability.setPatientMessage(doctorAvailabilityRequestDto.getPatientMessage());
		existingAvailability.setUpdatedBy(ownershipAuthorizationService.getCurrentAuthUser().getUsername());
		existingAvailability.setLastUpdatedTime(LocalDateTime.now());

		DoctorAvailability savedAvailability = doctorAvailabilityRepository.save(existingAvailability);
		notificationService.sendAutomaticNotificationsForAvailability(savedAvailability);
		return savedAvailability;
	}

	@Override
	public void deleteDoctorAvailability(Long id) {
		ownershipAuthorizationService.requireVerifiedDoctorAccess();
		DoctorAvailability existingAvailability = doctorAvailabilityRepository.findDoctorAvailabilityById(id);
		if (existingAvailability == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor availability not found with id: " + id);
		}
		ownershipAuthorizationService.requireDoctorOwnership(existingAvailability.getDoctorId());
		doctorAvailabilityRepository.deleteById(id);
	}

	private String normalizeAvailabilityStatus(String availabilityStatus) {
		if (availabilityStatus == null || availabilityStatus.isBlank()) {
			return "available";
		}
		return availabilityStatus.trim().toLowerCase();
	}

	private Doctor requireCurrentDoctor() {
		Long currentDoctorId = ownershipAuthorizationService.requireCurrentUserDoctorId();
		Doctor currentDoctor = doctorRepository.findDoctorById(currentDoctorId);
		if (currentDoctor == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor profile not found for logged-in user");
		}
		return currentDoctor;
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
}
