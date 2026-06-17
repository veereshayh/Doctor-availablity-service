package com.doctoravailability.patient.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.doctoravailability.patient.RequestCorrelationFilter;
import com.doctoravailability.patient.client.DoctorServiceDtos.DoctorResponseDto;
import com.doctoravailability.patient.client.DoctorServiceDtos.HospitalResponseDto;
import com.doctoravailability.patient.client.DoctorServiceDtos.PagedResponseDto;

@FeignClient(name = "doctor-service", url = "${services.doctor.url:}",
		fallback = DoctorServiceClientFallback.class)
public interface DoctorServiceClient {

	@GetMapping("/doctor/{id}")
	DoctorResponseDto findDoctorById(@RequestHeader(RequestCorrelationFilter.REQUEST_ID_HEADER) String requestId,
			@PathVariable("id") Long doctorId);

	@GetMapping("/doctor/search-by-name")
	List<DoctorResponseDto> searchDoctorsByName(
			@RequestHeader(RequestCorrelationFilter.REQUEST_ID_HEADER) String requestId,
			@RequestParam("doctorName") String doctorName);

	@GetMapping("/doctor/search-by-hospital")
	List<DoctorResponseDto> searchDoctorsByHospitalName(
			@RequestHeader(RequestCorrelationFilter.REQUEST_ID_HEADER) String requestId,
			@RequestParam("hospitalName") String hospitalName);

	@GetMapping("/doctor/")
	PagedResponseDto<DoctorResponseDto> findDoctorsPage(
			@RequestHeader(RequestCorrelationFilter.REQUEST_ID_HEADER) String requestId,
			@RequestParam(value = "specilazation", required = false) String specilazation,
			@RequestParam(value = "city", required = false) String city,
			@RequestParam(value = "hospitalName", required = false) String hospitalName,
			@RequestParam("page") Integer page,
			@RequestParam("size") Integer size,
			@RequestParam("sortBy") String sortBy,
			@RequestParam("sortDir") String sortDir);

	default List<DoctorResponseDto> findDoctors(String specilazation, String city, String hospitalName, int size) {
		PagedResponseDto<DoctorResponseDto> response = findDoctorsPage(RequestCorrelationFilter.currentRequestId(),
				specilazation, city, hospitalName, 0, size, "doctorName", "asc");
		return response == null || response.content() == null ? List.of() : response.content();
	}

	@GetMapping("/hospital/search-by-name")
	List<HospitalResponseDto> searchHospitalsByName(
			@RequestHeader(RequestCorrelationFilter.REQUEST_ID_HEADER) String requestId,
			@RequestParam("hospitalName") String hospitalName);

	@GetMapping("/doctor/specializations/search")
	List<String> searchSpecializations(@RequestHeader(RequestCorrelationFilter.REQUEST_ID_HEADER) String requestId,
			@RequestParam("specialization") String specialization);

	@GetMapping("/doctor/cities/search")
	List<String> searchCities(@RequestHeader(RequestCorrelationFilter.REQUEST_ID_HEADER) String requestId,
			@RequestParam("city") String city);
}
