package com.doctoravailability.patient.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.doctoravailability.patient.model.Patient;

/** Provides CRUD, filtering, and Saga ownership lookups for patient profiles. */
public interface PatientRepository extends JpaRepository<Patient, Long>, JpaSpecificationExecutor<Patient> {

	/**
	 * Finds the unique patient profile created by a registration Saga. Spring
	 * Data derives an equality query on {@code registrationSagaId}.
	 */
	Optional<Patient> findByRegistrationSagaId(String registrationSagaId);
}
