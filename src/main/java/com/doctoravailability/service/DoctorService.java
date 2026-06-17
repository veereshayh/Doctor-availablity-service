package com.doctoravailability.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.doctoravailability.dto.DoctorRequestDto;
import com.doctoravailability.model.Doctor;

public interface DoctorService {

	Page<Doctor> findAllDoctors(String specilazation, String city, String hospitalName, Pageable pageable);

	Doctor addNewDoctor(DoctorRequestDto doctorRequestDto);

	Doctor findDoctorById(Long id);

	Doctor updateDoctor(Long id, DoctorRequestDto doctorRequestDto);

	void deleteDoctor(Long id);

	Doctor findDoctorForDisplay(Long id);
}
