package com.doctoravailability.Controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.dto.HospitalRequestDto;
import com.doctoravailability.dto.HospitalResponseDto;
import com.doctoravailability.dto.PagedResponseDto;
import com.doctoravailability.mapper.ApiMapper;
import com.doctoravailability.model.Hospital;
import com.doctoravailability.service.Hospitalservice;
import com.doctoravailability.util.PaginationUtils;


@RestController
@RequestMapping("/hospital")
public class HospitalController {
	
	
	@Autowired
	private Hospitalservice hospitalservice;
	
	
	@GetMapping("/")
	public ResponseEntity<PagedResponseDto<HospitalResponseDto>> findAllHospital(
			@RequestParam(required = false) String city,
			@RequestParam(required = false) String hospitalName,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size,
			@RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String sortDir) {
		Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, sortDir);
		Page<Hospital> hospitals = hospitalservice.findAllHospitals(city, hospitalName, pageable);
		return ResponseEntity.ok(PaginationUtils.toPagedResponse(hospitals, ApiMapper::toHospitalResponse, sortBy, sortDir));
	}
	
	
	@PostMapping("/")
	public ResponseEntity<HospitalResponseDto> addTheHospital(@Valid @RequestBody HospitalRequestDto hospitalRequestDto){
		Hospital saved = hospitalservice.addNewHospital(hospitalRequestDto);
		return ResponseEntity.ok(ApiMapper.toHospitalResponse(saved));
		
	}
	
	@GetMapping("/{id}")
	 public ResponseEntity<HospitalResponseDto> findHospitalById(@PathVariable Long id){
		Hospital hospital= hospitalservice.findHospitalById(id);
		
		return ResponseEntity.ok(ApiMapper.toHospitalResponse(hospital));
	}

	@PutMapping("/{id}")
	public ResponseEntity<HospitalResponseDto> updateHospital(@PathVariable Long id, @Valid @RequestBody HospitalRequestDto hospitalRequestDto) {
		Hospital updatedHospital = hospitalservice.updateHospital(id, hospitalRequestDto);
		return ResponseEntity.ok(ApiMapper.toHospitalResponse(updatedHospital));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteHospital(@PathVariable Long id) {
		hospitalservice.deleteHospital(id);
		return ResponseEntity.ok("Hospital deleted successfully");
	}
	

}
