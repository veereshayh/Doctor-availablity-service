package com.doctoravailability.patient.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.doctoravailability.patient.dto.PatientRequestDto;
import com.doctoravailability.patient.model.Patient;

public interface PatientService {

	Page<Patient> findAllPatients(String city, String preferredNotificationType, Pageable pageable);

	Patient addNewPatient(PatientRequestDto patientRequestDto);

	Patient addRegistrationPatient(PatientRequestDto patientRequestDto, String sagaId);

	void compensateRegistrationPatient(String sagaId, Long patientId);

	Patient findPatientById(Long id);

	Patient updatePatient(Long id, PatientRequestDto patientRequestDto);

	void deletePatient(Long id);
}
