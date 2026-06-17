package com.doctoravailability.patient.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.patient.dto.PatientRequestDto;
import com.doctoravailability.patient.model.Patient;
import com.doctoravailability.patient.repo.PatientRepository;

import jakarta.persistence.criteria.Predicate;

/**
 * Implements patient profile CRUD, filtering, and idempotent participation in
 * the distributed registration Saga.
 */
@Service
public class PatientServiceImpl implements PatientService {

	private final PatientRepository patientRepository;

	public PatientServiceImpl(PatientRepository patientRepository) {
		this.patientRepository = patientRepository;
	}

	/** Creates a patient outside the distributed registration workflow. */
	@Override
	public Page<Patient> findAllPatients(String city, String preferredNotificationType, Pageable pageable) {
		return patientRepository.findAll(filterBy(city, preferredNotificationType), pageable);
	}

	/** Returns the existing Saga-owned profile on retry or creates it once. */
	@Override
	public Patient addNewPatient(PatientRequestDto patientRequestDto) {
		return createPatient(patientRequestDto, null);
	}

	/**
	 * Deletes only the patient created by the same Saga. A profile supplied by
	 * ID during registration is never marked as Saga-owned and cannot be removed.
	 */
	@Override
	public Patient addRegistrationPatient(PatientRequestDto patientRequestDto, String sagaId) {
		return patientRepository.findByRegistrationSagaId(sagaId)
				.orElseGet(() -> createPatient(patientRequestDto, sagaId));
	}

	@Override
	public void compensateRegistrationPatient(String sagaId, Long patientId) {
		patientRepository.findByRegistrationSagaId(sagaId).ifPresent(patient -> {
			if (!patient.getId().equals(patientId)) {
				throw new ResponseStatusException(HttpStatus.CONFLICT,
						"Saga does not own patient profile " + patientId);
			}
			patientRepository.delete(patient);
		});
	}

	/** Copies validated request data and records optional Saga ownership. */
	private Patient createPatient(PatientRequestDto patientRequestDto, String sagaId) {
		Patient patient = new Patient();
		applyPatientDetails(patient, patientRequestDto);
		patient.setRegistrationSagaId(sagaId);
		return patientRepository.save(patient);
	}

	@Override
	public Patient findPatientById(Long id) {
		return patientRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found with id: " + id));
	}

	@Override
	public Patient updatePatient(Long id, PatientRequestDto patientRequestDto) {
		Patient existingPatient = findPatientById(id);
		applyPatientDetails(existingPatient, patientRequestDto);
		return patientRepository.save(existingPatient);
	}

	@Override
	public void deletePatient(Long id) {
		if (!patientRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found with id: " + id);
		}
		patientRepository.deleteById(id);
	}

	private void applyPatientDetails(Patient patient, PatientRequestDto patientRequestDto) {
		patient.setPatientName(patientRequestDto.getPatientName());
		patient.setMobileNumber(patientRequestDto.getMobileNumber());
		patient.setEmail(patientRequestDto.getEmail());
		patient.setCity(patientRequestDto.getCity());
		patient.setPreferredNotificationType(patientRequestDto.getPreferredNotificationType());
		patient.setNotificationEnabled(patientRequestDto.isNotificationEnabled());
	}

	private Specification<Patient> filterBy(String city, String preferredNotificationType) {
		return (root, query, cb) -> {
			Predicate predicate = cb.conjunction();
			if (city != null && !city.isBlank()) {
				predicate = cb.and(predicate, cb.like(cb.lower(root.get("city")), "%" + city.toLowerCase() + "%"));
			}
			if (preferredNotificationType != null && !preferredNotificationType.isBlank()) {
				predicate = cb.and(predicate, cb.like(cb.lower(root.get("preferredNotificationType")),
						"%" + preferredNotificationType.toLowerCase() + "%"));
			}
			return predicate;
		};
	}
}
