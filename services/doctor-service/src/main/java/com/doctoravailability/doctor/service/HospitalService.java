package com.doctoravailability.doctor.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.doctoravailability.doctor.dto.HospitalRequestDto;
import com.doctoravailability.doctor.model.Hospital;

public interface HospitalService {

	Page<Hospital> findAllHospitals(String city, String hospitalName, Pageable pageable);

	Hospital addNewHospital(HospitalRequestDto hospitalRequestDto);

	Hospital findHospitalById(Long id);

	Hospital updateHospital(Long id, HospitalRequestDto hospitalRequestDto);

	void deleteHospital(Long id);

	List<Hospital> searchHospitalsByName(String hospitalName);
}
