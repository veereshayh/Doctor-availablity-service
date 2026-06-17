package com.doctoravailability.admin.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.doctoravailability.admin.dto.DoctorResponseDto;
import com.doctoravailability.admin.dto.DoctorVerificationUpdateRequest;

@FeignClient(name = "doctor-service")
public interface DoctorAdminClient {

	@GetMapping("/doctor/{id}")
	DoctorResponseDto findDoctorById(@PathVariable Long id);

	@PostMapping("/doctor/{id}/verification")
	DoctorResponseDto updateVerification(@PathVariable Long id, @RequestBody DoctorVerificationUpdateRequest request);
}
