package com.doctoravailability.repo;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.doctoravailability.model.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

	Patient findPatientById(Long id);

	boolean existsByEmailIgnoreCase(String email);
}
