package com.doctoravailability.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.doctoravailability.model.Doctor;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

	Doctor findDoctorById(Long id);

	List<Doctor> findByHospitalNameAndSpecilazation(String hospitalName, String specilazation);

	List<Doctor> findByHospitalName(String hospitalName);

	List<Doctor> findByHospitalNameContainingIgnoreCase(String hospitalName);

	List<Doctor> findByHospitalNameContainingIgnoreCaseAndSpecilazationIgnoreCase(String hospitalName,
			String specilazation);

	List<Doctor> findByCityAndSpecilazation(String city, String specilazation);

	List<Doctor> findByCityIgnoreCaseAndSpecilazationIgnoreCase(String city, String specilazation);

	List<Doctor> findBySpecilazationIgnoreCase(String specilazation);

	List<Doctor> findByCityIgnoreCase(String city);

	List<Doctor> findByDoctorNameContainingIgnoreCaseOrderByDoctorNameAsc(String doctorName);

	@Query("select distinct d.specilazation from Doctor d where lower(d.specilazation) like lower(concat('%', :term, '%')) order by d.specilazation")
	List<String> findDistinctSpecializationsContaining(@Param("term") String term);

	@Query("select distinct d.city from Doctor d where lower(d.city) like lower(concat('%', :term, '%')) order by d.city")
	List<String> findDistinctCitiesContaining(@Param("term") String term);
}
