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

import com.doctoravailability.doctor.dto.DoctorRequestDto;
import com.doctoravailability.doctor.model.Doctor;
import com.doctoravailability.doctor.model.Hospital;
import com.doctoravailability.doctor.repo.DoctorRepository;
import com.doctoravailability.doctor.repo.HospitalRepository;

import jakarta.persistence.criteria.Predicate;

/**
 * Implements doctor profile persistence, filtering, cache invalidation, and
 * idempotent registration-Saga participation.
 */
@Service
public class DoctorServiceImpl implements DoctorService {

	private final DoctorRepository doctorRepository;
	private final HospitalRepository hospitalRepository;

	public DoctorServiceImpl(DoctorRepository doctorRepository, HospitalRepository hospitalRepository) {
		this.doctorRepository = doctorRepository;
		this.hospitalRepository = hospitalRepository;
	}

	/** Creates a normal doctor profile that is not owned by a registration Saga. */
	@Override
	public Page<Doctor> findAllDoctors(String specilazation, String city, String hospitalName, Pageable pageable) {
		return doctorRepository.findAll(filterBy(specilazation, city, hospitalName), pageable);
	}

	/**
	 * Creates one doctor profile per Saga ID. A retry returns the existing
	 * profile, preventing duplicate doctors after a timeout or lost response.
	 */
	@Override
	@CacheEvict(cacheNames = { "doctorById", "doctorsByName", "doctorsByHospital", "specializationsByPrefix",
			"citiesByPrefix" }, allEntries = true)
	public Doctor addNewDoctor(DoctorRequestDto doctorRequestDto) {
		return createDoctor(doctorRequestDto, null);
	}

	/**
	 * Compensates profile creation only when the Saga ownership marker matches.
	 * A missing record means an earlier retry already completed the rollback.
	 */
	@Override
	@CacheEvict(cacheNames = { "doctorById", "doctorsByName", "doctorsByHospital", "specializationsByPrefix",
			"citiesByPrefix" }, allEntries = true)
	public Doctor addRegistrationDoctor(DoctorRequestDto doctorRequestDto, String sagaId) {
		return doctorRepository.findByRegistrationSagaId(sagaId)
				.orElseGet(() -> createDoctor(doctorRequestDto, sagaId));
	}

	@Override
	@CacheEvict(cacheNames = { "doctorById", "doctorsByName", "doctorsByHospital", "specializationsByPrefix",
			"citiesByPrefix" }, allEntries = true)
	public void compensateRegistrationDoctor(String sagaId, Long doctorId) {
		doctorRepository.findByRegistrationSagaId(sagaId).ifPresent(doctor -> {
			if (!doctor.getId().equals(doctorId)) {
				throw new ResponseStatusException(HttpStatus.CONFLICT,
						"Saga does not own doctor profile " + doctorId);
			}
			doctorRepository.delete(doctor);
		});
	}

	/** Applies common creation defaults and optionally records Saga ownership. */
	private Doctor createDoctor(DoctorRequestDto doctorRequestDto, String sagaId) {
		Doctor doctor = new Doctor();
		applyDoctorDetails(doctor, doctorRequestDto);
		doctor.setVerificationStatus("PENDING");
		doctor.setVerificationNotes("Doctor profile created. Waiting for admin verification.");
		doctor.setRegistrationSagaId(sagaId);
		return doctorRepository.save(doctor);
	}

	@Override
	@Cacheable(cacheNames = "doctorById", key = "#id")
	public Doctor findDoctorById(Long id) {
		return doctorRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found with id: " + id));
	}

	@Override
	@CacheEvict(cacheNames = { "doctorById", "doctorsByName", "doctorsByHospital", "specializationsByPrefix",
			"citiesByPrefix" }, allEntries = true)
	public Doctor updateDoctor(Long id, DoctorRequestDto doctorRequestDto) {
		Doctor existingDoctor = findDoctorById(id);
		applyDoctorDetails(existingDoctor, doctorRequestDto);
		return doctorRepository.save(existingDoctor);
	}

	@Override
	@CacheEvict(cacheNames = { "doctorById", "doctorsByName", "doctorsByHospital", "specializationsByPrefix",
			"citiesByPrefix" }, allEntries = true)
	public void deleteDoctor(Long id) {
		if (!doctorRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found with id: " + id);
		}
		doctorRepository.deleteById(id);
	}

	@Override
	@CacheEvict(cacheNames = { "doctorById", "doctorsByName", "doctorsByHospital" }, allEntries = true)
	public Doctor updateVerificationStatus(Long id, String status, String notes) {
		Doctor doctor = findDoctorById(id);
		String normalizedStatus = status == null ? "" : status.trim().toUpperCase();
		if (!normalizedStatus.equals("PENDING") && !normalizedStatus.equals("APPROVED")
				&& !normalizedStatus.equals("REJECTED")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status must be PENDING, APPROVED, or REJECTED");
		}
		doctor.setVerificationStatus(normalizedStatus);
		doctor.setVerificationNotes(notes);
		return doctorRepository.save(doctor);
	}

	@Override
	@Cacheable(cacheNames = "doctorsByName", key = "#doctorName.trim().toLowerCase()",
			condition = "#doctorName != null && !#doctorName.isBlank()")
	public List<Doctor> searchDoctorsByName(String doctorName) {
		if (doctorName == null || doctorName.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "doctorName is required");
		}
		return doctorRepository.findByDoctorNameContainingIgnoreCaseOrderByDoctorNameAsc(doctorName.trim());
	}

	@Override
	@Cacheable(cacheNames = "doctorsByHospital", key = "#hospitalName.trim().toLowerCase()",
			condition = "#hospitalName != null && !#hospitalName.isBlank()")
	public List<Doctor> searchDoctorsByHospitalName(String hospitalName) {
		if (hospitalName == null || hospitalName.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "hospitalName is required");
		}
		return doctorRepository.findByHospitalNameContainingIgnoreCase(hospitalName.trim());
	}

	@Override
	@Cacheable(cacheNames = "specializationsByPrefix", key = "#specialization.trim().toLowerCase()",
			condition = "#specialization != null && !#specialization.isBlank()")
	public List<String> searchSpecializations(String specialization) {
		if (specialization == null || specialization.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "specialization is required");
		}
		return doctorRepository.findDistinctSpecializationsContaining(specialization.trim());
	}

	@Override
	@Cacheable(cacheNames = "citiesByPrefix", key = "#city.trim().toLowerCase()",
			condition = "#city != null && !#city.isBlank()")
	public List<String> searchCities(String city) {
		if (city == null || city.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "city is required");
		}
		return doctorRepository.findDistinctCitiesContaining(city.trim());
	}

	private void applyDoctorDetails(Doctor doctor, DoctorRequestDto doctorRequestDto) {
		doctor.setDoctorName(doctorRequestDto.getDoctorName());
		doctor.setSpecilazation(doctorRequestDto.getSpecilazation());
		if (doctorRequestDto.getHospitalId() != null) {
			Hospital hospital = hospitalRepository.findById(doctorRequestDto.getHospitalId())
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
							"Hospital not found with id: " + doctorRequestDto.getHospitalId()));
			doctor.setHospitalId(hospital.getId());
			doctor.setHospitalName(hospital.getHospitalName());
			doctor.setCity(hospital.getCity());
			return;
		}
		doctor.setHospitalId(null);
		doctor.setHospitalName(doctorRequestDto.getHospitalName());
		doctor.setCity(doctorRequestDto.getCity());
	}

	private Specification<Doctor> filterBy(String specilazation, String city, String hospitalName) {
		return (root, query, cb) -> {
			Predicate predicate = cb.conjunction();
			if (specilazation != null && !specilazation.isBlank()) {
				predicate = cb.and(predicate,
						cb.like(cb.lower(root.get("specilazation")), "%" + specilazation.toLowerCase() + "%"));
			}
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
