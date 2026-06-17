package com.doctoravailability.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.doctoravailability.dto.HospitalRequestDto;
import com.doctoravailability.model.Hospital;

public interface Hospitalservice {
  
	Page<Hospital> findAllHospitals(String city, String hospitalName, Pageable pageable);

	Hospital addNewHospital(HospitalRequestDto hospitalRequestDto);

	Hospital findHospitalById(Long id);

	Hospital updateHospital(Long id, HospitalRequestDto hospitalRequestDto);

	void deleteHospital(Long id);
}
