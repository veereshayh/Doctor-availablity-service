package com.doctoravailability.doctor.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.doctoravailability.doctor.model.Hospital;

public interface HospitalRepository extends JpaRepository<Hospital, Long>, JpaSpecificationExecutor<Hospital> {

	Hospital findFirstByHospitalNameIgnoreCase(String hospitalName);

	List<Hospital> findByHospitalNameContainingIgnoreCaseOrderByHospitalNameAsc(String hospitalName);
}
