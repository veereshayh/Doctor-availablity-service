package com.doctoravailability.patient.client;

import java.util.List;
import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.doctoravailability.patient.RequestCorrelationFilter;
import com.doctoravailability.patient.client.AvailabilityServiceDtos.AvailabilitySearchRequest;
import com.doctoravailability.patient.client.AvailabilityServiceDtos.DoctorAvailabilityResponseDto;

@FeignClient(name = "availability-service", url = "${services.availability.url:}",
		fallback = AvailabilityServiceClientFallback.class)
public interface AvailabilityServiceClient {

	@GetMapping("/availability/doctor/{doctorId}")
	DoctorAvailabilityResponseDto findAvailabilityByDoctorId(
			@RequestHeader(RequestCorrelationFilter.REQUEST_ID_HEADER) String requestId,
			@PathVariable("doctorId") Long doctorId,
			@RequestParam("availableDate") String availableDate);

	@PostMapping("/availability/search")
	Map<Long, DoctorAvailabilityResponseDto> findAvailableByDoctorIds(
			@RequestHeader(RequestCorrelationFilter.REQUEST_ID_HEADER) String requestId,
			@RequestBody AvailabilitySearchRequest request);

	default Map<Long, DoctorAvailabilityResponseDto> findAvailableByDoctorIds(List<Long> doctorIds,
			java.time.LocalDate availableDate) {
		return findAvailableByDoctorIds(RequestCorrelationFilter.currentRequestId(),
				new AvailabilitySearchRequest(doctorIds, availableDate));
	}
}
