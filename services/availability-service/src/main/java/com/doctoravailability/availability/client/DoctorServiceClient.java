package com.doctoravailability.availability.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.doctoravailability.availability.RequestCorrelationFilter;

@FeignClient(name = "doctor-service", url = "${services.doctor.url:}",
		fallback = DoctorServiceClientFallback.class)
public interface DoctorServiceClient {

	public record DoctorResponseDto(
			Long id,
			String doctorName,
			String specilazation,
			String hospitalName,
			String city,
			Long hospitalId,
			String doctorPhotoUrl,
			String verificationStatus,
			String verificationNotes) {
	}

	public record HospitalResponseDto(Long id, String hospitalName, String address, String city) {
	}

	@GetMapping("/doctor/{id}")
	DoctorResponseDto findDoctorById(@RequestHeader(RequestCorrelationFilter.REQUEST_ID_HEADER) String requestId,
			@PathVariable("id") Long doctorId);

	@GetMapping("/hospital/{id}")
	HospitalResponseDto getHospitalById(@RequestHeader(RequestCorrelationFilter.REQUEST_ID_HEADER) String requestId,
			@PathVariable("id") Long hospitalId);

	default HospitalResponseDto findHospitalById(Long hospitalId) {
		if (hospitalId == null) {
			return null;
		}
		return getHospitalById(RequestCorrelationFilter.currentRequestId(), hospitalId);
	}
}
