package com.doctoravailability.serviceimpl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.dto.PatientSubscriptionRequestDto;
import com.doctoravailability.model.PatientSubscription;
import com.doctoravailability.repo.PatientSubscriptionRepository;
import com.doctoravailability.security.OwnershipAuthorizationService;
import com.doctoravailability.service.PatientSubscriptionService;

@Service
public class PatientSubscriptionServiceImpl implements PatientSubscriptionService {

	@Autowired
	private PatientSubscriptionRepository patientSubscriptionRepository;

	@Autowired
	private OwnershipAuthorizationService ownershipAuthorizationService;

	@Override
	public Page<PatientSubscription> findAllSubscriptions(Boolean active, LocalDate requiredDate, Long doctorId,
			String hospitalName, String specilazation, String city, Pageable pageable) {
		Long currentPatientId = ownershipAuthorizationService.requireCurrentUserPatientId();
		return findByFilters(currentPatientId, active, requiredDate, doctorId, hospitalName, specilazation, city,
				pageable);
	}

	@Override
	public PatientSubscription addSubscription(PatientSubscriptionRequestDto patientSubscriptionRequestDto) {
		ownershipAuthorizationService.requirePatientOwnership(patientSubscriptionRequestDto.getPatientId());
		PatientSubscription patientSubscription = new PatientSubscription();
		patientSubscription.setPatientId(patientSubscriptionRequestDto.getPatientId());
		patientSubscription.setDoctorId(patientSubscriptionRequestDto.getDoctorId());
		patientSubscription.setHospitalName(patientSubscriptionRequestDto.getHospitalName());
		patientSubscription.setSpecilazation(patientSubscriptionRequestDto.getSpecilazation());
		patientSubscription.setCity(patientSubscriptionRequestDto.getCity());
		patientSubscription.setRequiredDate(patientSubscriptionRequestDto.getRequiredDate());
		patientSubscription.setActive(patientSubscriptionRequestDto.isActive());
		return patientSubscriptionRepository.save(patientSubscription);
	}

	@Override
	public PatientSubscription findSubscriptionById(Long id) {
		PatientSubscription patientSubscription = patientSubscriptionRepository.findPatientSubscriptionById(id);
		if (patientSubscription == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subscription not found with id: " + id);
		}
		ownershipAuthorizationService.requirePatientOwnership(patientSubscription.getPatientId());
		return patientSubscription;
	}

	@Override
	public Page<PatientSubscription> findSubscriptionsByPatientId(Long patientId, Boolean active, LocalDate requiredDate,
			Long doctorId, String hospitalName, String specilazation, String city, Pageable pageable) {
		ownershipAuthorizationService.requirePatientOwnership(patientId);
		return findByFilters(patientId, active, requiredDate, doctorId, hospitalName, specilazation, city, pageable);
	}

	@Override
	public List<PatientSubscription> findActiveSubscriptionsByDate(LocalDate requiredDate) {
		return patientSubscriptionRepository.findByActiveTrueAndRequiredDate(requiredDate);
	}

	@Override
	public PatientSubscription updateSubscription(Long id, PatientSubscriptionRequestDto patientSubscriptionRequestDto) {
		PatientSubscription existingSubscription = patientSubscriptionRepository.findPatientSubscriptionById(id);
		if (existingSubscription == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subscription not found with id: " + id);
		}
		ownershipAuthorizationService.requirePatientOwnership(existingSubscription.getPatientId());
		ownershipAuthorizationService.requirePatientOwnership(patientSubscriptionRequestDto.getPatientId());

		existingSubscription.setPatientId(patientSubscriptionRequestDto.getPatientId());
		existingSubscription.setDoctorId(patientSubscriptionRequestDto.getDoctorId());
		existingSubscription.setHospitalName(patientSubscriptionRequestDto.getHospitalName());
		existingSubscription.setSpecilazation(patientSubscriptionRequestDto.getSpecilazation());
		existingSubscription.setCity(patientSubscriptionRequestDto.getCity());
		existingSubscription.setRequiredDate(patientSubscriptionRequestDto.getRequiredDate());
		existingSubscription.setActive(patientSubscriptionRequestDto.isActive());

		return patientSubscriptionRepository.save(existingSubscription);
	}

	@Override
	public void deleteSubscription(Long id) {
		PatientSubscription existingSubscription = patientSubscriptionRepository.findPatientSubscriptionById(id);
		if (existingSubscription == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subscription not found with id: " + id);
		}
		ownershipAuthorizationService.requirePatientOwnership(existingSubscription.getPatientId());
		patientSubscriptionRepository.deleteById(id);
	}

	private Page<PatientSubscription> findByFilters(Long patientId, Boolean active, LocalDate requiredDate,
			Long doctorId, String hospitalName, String specilazation, String city, Pageable pageable) {
		return patientSubscriptionRepository.findByPatientAndSearchFilters(patientId, active, requiredDate, doctorId,
				normalize(hospitalName), normalize(specilazation), normalize(city), pageable);
	}

	private String normalize(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}
}
