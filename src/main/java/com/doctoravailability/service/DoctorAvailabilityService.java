package com.doctoravailability.service;


import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.doctoravailability.dto.DoctorAvailabilityRequestDto;
import com.doctoravailability.model.DoctorAvailability;

public interface DoctorAvailabilityService {

	Page<DoctorAvailability> findAllDoctorAvailability(LocalDate availableDate, String availabilityStatus,
			Pageable pageable);

	DoctorAvailability addDoctorAvailability(DoctorAvailabilityRequestDto doctorAvailabilityRequestDto);

	DoctorAvailability findDoctorAvailabilityById(Long id);

	Page<DoctorAvailability> findDoctorAvailabilityByDoctorId(Long doctorId, LocalDate availableDate,
			String availabilityStatus, Pageable pageable);

	DoctorAvailability updateDoctorAvailability(Long id, DoctorAvailabilityRequestDto doctorAvailabilityRequestDto);

	void deleteDoctorAvailability(Long id);
}
