package com.doctoravailability.doctor.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.doctoravailability.doctor.model.Doctor;

/**
 * Provides CRUD, filter, autocomplete, and registration-Saga lookups for
 * doctor profiles.
 */
public interface DoctorRepository extends JpaRepository<Doctor, Long>, JpaSpecificationExecutor<Doctor> {

	List<Doctor> findByDoctorNameContainingIgnoreCaseOrderByDoctorNameAsc(String doctorName);

	List<Doctor> findByHospitalNameContainingIgnoreCase(String hospitalName);

	List<Doctor> findByHospitalNameContainingIgnoreCaseAndSpecilazationIgnoreCase(String hospitalName,
			String specilazation);

	List<Doctor> findByCityIgnoreCaseAndSpecilazationIgnoreCase(String city, String specilazation);

	List<Doctor> findBySpecilazationIgnoreCase(String specilazation);

	List<Doctor> findByCityIgnoreCase(String city);

	/**
	 * Finds the profile created for a specific registration Saga.
	 *
	 * <p>The database has a unique index on this value, so a repeated create
	 * request returns the original profile instead of inserting a duplicate.</p>
	 */
	Optional<Doctor> findByRegistrationSagaId(String registrationSagaId);

	/**
	 * Returns unique specialization values containing the supplied text,
	 * case-insensitively, sorted for use in autocomplete controls.
	 */
	@Query("select distinct d.specilazation from Doctor d where lower(d.specilazation) like lower(concat('%', :term, '%')) order by d.specilazation")
	List<String> findDistinctSpecializationsContaining(@Param("term") String term);

	/**
	 * Returns unique city values containing the supplied text,
	 * case-insensitively, sorted for use in autocomplete controls.
	 */
	@Query("select distinct d.city from Doctor d where lower(d.city) like lower(concat('%', :term, '%')) order by d.city")
	List<String> findDistinctCitiesContaining(@Param("term") String term);
}
