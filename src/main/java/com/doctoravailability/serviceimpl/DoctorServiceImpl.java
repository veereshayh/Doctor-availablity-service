package com.doctoravailability.serviceimpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.dto.DoctorRequestDto;
import com.doctoravailability.model.Doctor;
import com.doctoravailability.model.Hospital;
import com.doctoravailability.repo.DoctorRepository;
import com.doctoravailability.repo.HospitalRepository;
import com.doctoravailability.security.OwnershipAuthorizationService;
import com.doctoravailability.service.DoctorService;

@Service
public class DoctorServiceImpl implements DoctorService {

	@Autowired
	private DoctorRepository doctorRepository;

	@Autowired
	private HospitalRepository hospitalRepository;

	@Autowired
	private OwnershipAuthorizationService ownershipAuthorizationService;

	@Override
	public Page<Doctor> findAllDoctors(String specilazation, String city, String hospitalName, Pageable pageable) {
		Long currentDoctorId = ownershipAuthorizationService.requireCurrentUserDoctorId();
		Doctor currentDoctor = findDoctorById(currentDoctorId);
		boolean matches = matchesText(currentDoctor.getSpecilazation(), specilazation)
				&& matchesText(currentDoctor.getCity(), city)
				&& matchesText(currentDoctor.getHospitalName(), hospitalName);
		List<Doctor> filtered = matches ? List.of(currentDoctor) : List.of();
		return toPage(filtered, pageable);
	}

	@Override
	public Doctor addNewDoctor(DoctorRequestDto doctorRequestDto) {
		Doctor doctor = new Doctor();
		applyDoctorDetails(doctor, doctorRequestDto);
		return doctorRepository.save(doctor);
	}

	@Override
	public Doctor findDoctorById(Long id) {
		ownershipAuthorizationService.requireDoctorOwnership(id);
		return findDoctorForDisplay(id);
	}

	@Override
	public Doctor findDoctorForDisplay(Long id) {
		Doctor doctor = doctorRepository.findDoctorById(id);
		if (doctor == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found with id: " + id);
		}
		return doctor;
	}

	@Override
	public Doctor updateDoctor(Long id, DoctorRequestDto doctorRequestDto) {
		ownershipAuthorizationService.requireDoctorOwnership(id);
		ownershipAuthorizationService.requireVerifiedDoctorAccess();
		Doctor existingDoctor = doctorRepository.findDoctorById(id);
		if (existingDoctor == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found with id: " + id);
		}

		applyDoctorDetails(existingDoctor, doctorRequestDto);

		return doctorRepository.save(existingDoctor);
	}

	@Override
	public void deleteDoctor(Long id) {
		ownershipAuthorizationService.requireDoctorOwnership(id);
		ownershipAuthorizationService.requireVerifiedDoctorAccess();
		if (!doctorRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found with id: " + id);
		}
		doctorRepository.deleteById(id);
	}

	private void applyDoctorDetails(Doctor doctor, DoctorRequestDto doctorRequestDto) {
		doctor.setDoctorName(doctorRequestDto.getDoctorName());
		doctor.setSpecilazation(doctorRequestDto.getSpecilazation());

		if (doctorRequestDto.getHospitalId() != null) {
			Hospital hospital = hospitalRepository.findHospitalById(doctorRequestDto.getHospitalId());
			if (hospital == null) {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Hospital not found with id: " + doctorRequestDto.getHospitalId());
			}
			doctor.setHospitalId(hospital.getId());
			doctor.setHospitalName(hospital.getHospitalName());
			doctor.setCity(hospital.getCity());
		} else {
			doctor.setHospitalId(null);
			doctor.setHospitalName(doctorRequestDto.getHospitalName());
			doctor.setCity(doctorRequestDto.getCity());
		}
	}

	private boolean matchesText(String actualValue, String expectedValue) {
		if (expectedValue == null || expectedValue.isBlank()) {
			return true;
		}
		if (actualValue == null) {
			return false;
		}
		return actualValue.toLowerCase().contains(expectedValue.trim().toLowerCase());
	}

	private Page<Doctor> toPage(List<Doctor> doctors, Pageable pageable) {
		int start = (int) pageable.getOffset();
		if (start >= doctors.size()) {
			return new PageImpl<>(List.of(), pageable, doctors.size());
		}
		int end = Math.min(start + pageable.getPageSize(), doctors.size());
		return new PageImpl<>(doctors.subList(start, end), pageable, doctors.size());
	}
}
