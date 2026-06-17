package com.doctoravailability.repo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

import com.doctoravailability.model.Hospital;

@Repository
public interface HospitalRepository extends JpaRepository<Hospital,Long> {

	Hospital findHospitalById(Long id);

	Hospital findFirstByHospitalNameIgnoreCase(String hospitalName);

	List<Hospital> findByHospitalNameContainingIgnoreCaseOrderByHospitalNameAsc(String hospitalName);

}
