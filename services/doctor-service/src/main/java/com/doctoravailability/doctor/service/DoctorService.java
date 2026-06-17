package com.doctoravailability.doctor.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.doctoravailability.doctor.dto.DoctorRequestDto;
import com.doctoravailability.doctor.model.Doctor;

public interface DoctorService {

	Page<Doctor> findAllDoctors(String specilazation, String city, String hospitalName, Pageable pageable);

	Doctor addNewDoctor(DoctorRequestDto doctorRequestDto);

	Doctor addRegistrationDoctor(DoctorRequestDto doctorRequestDto, String sagaId);

	void compensateRegistrationDoctor(String sagaId, Long doctorId);

	Doctor findDoctorById(Long id);

	Doctor updateDoctor(Long id, DoctorRequestDto doctorRequestDto);

	void deleteDoctor(Long id);

	Doctor updateVerificationStatus(Long id, String status, String notes);

	List<Doctor> searchDoctorsByName(String doctorName);

	List<Doctor> searchDoctorsByHospitalName(String hospitalName);

	List<String> searchSpecializations(String specialization);

	List<String> searchCities(String city);
}
