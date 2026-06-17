package com.doctoravailability.doctor.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.doctor.dto.HospitalRequestDto;
import com.doctoravailability.doctor.model.Hospital;
import com.doctoravailability.doctor.repo.HospitalRepository;

import jakarta.persistence.criteria.Predicate;

@Service
public class HospitalServiceImpl implements HospitalService {

	private final HospitalRepository hospitalRepository;

	public HospitalServiceImpl(HospitalRepository hospitalRepository) {
		this.hospitalRepository = hospitalRepository;
	}

	@Override
	public Page<Hospital> findAllHospitals(String city, String hospitalName, Pageable pageable) {
		return hospitalRepository.findAll(filterBy(city, hospitalName), pageable);
	}

	@Override
	@CacheEvict(cacheNames = { "hospitalById", "hospitalsByName", "doctorsByHospital", "citiesByPrefix" },
			allEntries = true)
	public Hospital addNewHospital(HospitalRequestDto hospitalRequestDto) {
		Hospital hospital = new Hospital();
		applyHospitalDetails(hospital, hospitalRequestDto);
		return hospitalRepository.save(hospital);
	}

	@Override
	@Cacheable(cacheNames = "hospitalById", key = "#id")
	public Hospital findHospitalById(Long id) {
		return hospitalRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hospital not found with id: " + id));
	}

	@Override
	@CacheEvict(cacheNames = { "hospitalById", "hospitalsByName", "doctorsByHospital", "citiesByPrefix" },
			allEntries = true)
	public Hospital updateHospital(Long id, HospitalRequestDto hospitalRequestDto) {
		Hospital existingHospital = findHospitalById(id);
		applyHospitalDetails(existingHospital, hospitalRequestDto);
		return hospitalRepository.save(existingHospital);
	}

	@Override
	@CacheEvict(cacheNames = { "hospitalById", "hospitalsByName", "doctorsByHospital", "citiesByPrefix" },
			allEntries = true)
	public void deleteHospital(Long id) {
		if (!hospitalRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Hospital not found with id: " + id);
		}
		hospitalRepository.deleteById(id);
	}

	@Override
	@Cacheable(cacheNames = "hospitalsByName", key = "#hospitalName.trim().toLowerCase()",
			condition = "#hospitalName != null && !#hospitalName.isBlank()")
	public List<Hospital> searchHospitalsByName(String hospitalName) {
		if (hospitalName == null || hospitalName.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "hospitalName is required");
		}
		return hospitalRepository.findByHospitalNameContainingIgnoreCaseOrderByHospitalNameAsc(hospitalName.trim());
	}

	private void applyHospitalDetails(Hospital hospital, HospitalRequestDto hospitalRequestDto) {
		hospital.setHospitalName(hospitalRequestDto.getHospitalName());
		hospital.setAddress(hospitalRequestDto.getAddress());
		hospital.setCity(hospitalRequestDto.getCity());
	}

	private Specification<Hospital> filterBy(String city, String hospitalName) {
		return (root, query, cb) -> {
			Predicate predicate = cb.conjunction();
			if (city != null && !city.isBlank()) {
				predicate = cb.and(predicate, cb.like(cb.lower(root.get("city")), "%" + city.toLowerCase() + "%"));
			}
			if (hospitalName != null && !hospitalName.isBlank()) {
				predicate = cb.and(predicate,
						cb.like(cb.lower(root.get("hospitalName")), "%" + hospitalName.toLowerCase() + "%"));
			}
			return predicate;
		};
	}
}
