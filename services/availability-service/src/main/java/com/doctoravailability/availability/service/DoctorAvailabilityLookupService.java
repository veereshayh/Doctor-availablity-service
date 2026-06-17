package com.doctoravailability.availability.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.doctoravailability.availability.dto.DoctorAvailabilityResponseDto;

public interface DoctorAvailabilityLookupService {

	DoctorAvailabilityResponseDto findAvailabilityByDoctorId(Long doctorId, LocalDate availableDate);

	Map<Long, DoctorAvailabilityResponseDto> findAvailableByDoctorIds(List<Long> doctorIds, LocalDate availableDate);
}
