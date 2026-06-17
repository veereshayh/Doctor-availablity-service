package com.doctoravailability.serviceimpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.dto.HospitalRequestDto;
import com.doctoravailability.model.Hospital;
import com.doctoravailability.repo.HospitalRepository;
import com.doctoravailability.security.OwnershipAuthorizationService;
import com.doctoravailability.service.Hospitalservice;

@Service
public class HospitalServiceImpl implements Hospitalservice {

	
	@Autowired
	private HospitalRepository hospitalrepository;

	@Autowired
	private OwnershipAuthorizationService ownershipAuthorizationService;
	
	@Override
	public Page<Hospital> findAllHospitals(String city, String hospitalName, Pageable pageable) {
		Hospital probe = new Hospital();
		if (city != null && !city.isBlank()) {
			probe.setCity(city);
		}
		if (hospitalName != null && !hospitalName.isBlank()) {
			probe.setHospitalName(hospitalName);
		}

		ExampleMatcher matcher = ExampleMatcher.matchingAll().withIgnoreNullValues().withIgnoreCase()
				.withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);
		Example<Hospital> example = Example.of(probe, matcher);
		return hospitalrepository.findAll(example, pageable);
		
	}

	@Override
	public Hospital addNewHospital(HospitalRequestDto hospitalRequestDto) {
		ownershipAuthorizationService.requireVerifiedDoctorAccess();
		Hospital hospital = new Hospital();
		hospital.setHospitalName(hospitalRequestDto.getHospitalName());
		hospital.setAddress(hospitalRequestDto.getAddress());
		hospital.setCity(hospitalRequestDto.getCity());
	    return hospitalrepository.save(hospital);
	}

	@Override
	public Hospital findHospitalById(Long id) {
		Hospital hospital= hospitalrepository.findHospitalById(id);
		if (hospital == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Hospital not found with id: " + id);
		}
		return hospital;
		
	}

	@Override
	public Hospital updateHospital(Long id, HospitalRequestDto hospitalRequestDto) {
		ownershipAuthorizationService.requireVerifiedDoctorAccess();
		Hospital existingHospital = hospitalrepository.findHospitalById(id);
		if (existingHospital == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Hospital not found with id: " + id);
		}

		existingHospital.setHospitalName(hospitalRequestDto.getHospitalName());
		existingHospital.setAddress(hospitalRequestDto.getAddress());
		existingHospital.setCity(hospitalRequestDto.getCity());

		return hospitalrepository.save(existingHospital);
	}

	@Override
	public void deleteHospital(Long id) {
		ownershipAuthorizationService.requireVerifiedDoctorAccess();
		if (!hospitalrepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Hospital not found with id: " + id);
		}
		hospitalrepository.deleteById(id);
	}




	
	

}
