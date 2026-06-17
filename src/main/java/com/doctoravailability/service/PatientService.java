package com.doctoravailability.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.doctoravailability.dto.PatientRequestDto;
import com.doctoravailability.model.Patient;

public interface PatientService {

	Page<Patient> findAllPatients(String city, String preferredNotificationType, Pageable pageable);

	Patient addNewPatient(PatientRequestDto patientRequestDto);

	Patient findPatientById(Long id);

	Patient updatePatient(Long id, PatientRequestDto patientRequestDto);

	void deletePatient(Long id);
}
