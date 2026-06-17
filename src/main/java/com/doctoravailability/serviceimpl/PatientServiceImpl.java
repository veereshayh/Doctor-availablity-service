package com.doctoravailability.serviceimpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.dto.PatientRequestDto;
import com.doctoravailability.model.Patient;
import com.doctoravailability.repo.PatientRepository;
import com.doctoravailability.security.OwnershipAuthorizationService;
import com.doctoravailability.service.PatientService;

@Service
public class PatientServiceImpl implements PatientService {

	@Autowired
	private PatientRepository patientRepository;

	@Autowired
	private OwnershipAuthorizationService ownershipAuthorizationService;

	@Override
	public Page<Patient> findAllPatients(String city, String preferredNotificationType, Pageable pageable) {
		Long currentPatientId = ownershipAuthorizationService.requireCurrentUserPatientId();
		Patient currentPatient = findPatientById(currentPatientId);
		boolean matches = matchesText(currentPatient.getCity(), city)
				&& matchesText(currentPatient.getPreferredNotificationType(), preferredNotificationType);
		List<Patient> filtered = matches ? List.of(currentPatient) : List.of();
		return toPage(filtered, pageable);
	}

	@Override
	public Patient addNewPatient(PatientRequestDto patientRequestDto) {
		Patient patient = new Patient();
		patient.setPatientName(patientRequestDto.getPatientName());
		patient.setMobileNumber(patientRequestDto.getMobileNumber());
		patient.setEmail(patientRequestDto.getEmail());
		patient.setCity(patientRequestDto.getCity());
		patient.setPreferredNotificationType(patientRequestDto.getPreferredNotificationType());
		patient.setNotificationEnabled(patientRequestDto.isNotificationEnabled());
		return patientRepository.save(patient);
	}

	@Override
	public Patient findPatientById(Long id) {
		ownershipAuthorizationService.requirePatientOwnership(id);
		Patient patient = patientRepository.findPatientById(id);
		if (patient == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found with id: " + id);
		}
		return patient;
	}

	@Override
	public Patient updatePatient(Long id, PatientRequestDto patientRequestDto) {
		ownershipAuthorizationService.requirePatientOwnership(id);
		Patient existingPatient = patientRepository.findPatientById(id);
		if (existingPatient == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found with id: " + id);
		}

		existingPatient.setPatientName(patientRequestDto.getPatientName());
		existingPatient.setMobileNumber(patientRequestDto.getMobileNumber());
		existingPatient.setEmail(patientRequestDto.getEmail());
		existingPatient.setCity(patientRequestDto.getCity());
		existingPatient.setPreferredNotificationType(patientRequestDto.getPreferredNotificationType());
		existingPatient.setNotificationEnabled(patientRequestDto.isNotificationEnabled());

		return patientRepository.save(existingPatient);
	}

	@Override
	public void deletePatient(Long id) {
		ownershipAuthorizationService.requirePatientOwnership(id);
		if (!patientRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found with id: " + id);
		}
		patientRepository.deleteById(id);
	}

	private boolean matchesText(String actualValue, String expectedValue) {
		if (expectedValue == null || expectedValue.isBlank()) {
			return true;
		}
		if (actualValue == null) {
			return false;
		}
		return actualValue.toLowerCase().contains(expectedValue.trim().toLowerCase());
	}

	private Page<Patient> toPage(List<Patient> patients, Pageable pageable) {
		int start = (int) pageable.getOffset();
		if (start >= patients.size()) {
			return new PageImpl<>(List.of(), pageable, patients.size());
		}
		int end = Math.min(start + pageable.getPageSize(), patients.size());
		return new PageImpl<>(patients.subList(start, end), pageable, patients.size());
	}
}
