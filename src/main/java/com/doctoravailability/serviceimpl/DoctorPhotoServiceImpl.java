package com.doctoravailability.serviceimpl;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.model.Doctor;
import com.doctoravailability.repo.DoctorRepository;
import com.doctoravailability.security.OwnershipAuthorizationService;
import com.doctoravailability.service.DoctorPhotoService;
import com.doctoravailability.service.DoctorPhotoStorageService;

@Service
public class DoctorPhotoServiceImpl implements DoctorPhotoService {

	private final DoctorRepository doctorRepository;
	private final OwnershipAuthorizationService ownershipAuthorizationService;
	private final DoctorPhotoStorageService doctorPhotoStorageService;

	public DoctorPhotoServiceImpl(DoctorRepository doctorRepository,
			OwnershipAuthorizationService ownershipAuthorizationService,
			DoctorPhotoStorageService doctorPhotoStorageService) {
		this.doctorRepository = doctorRepository;
		this.ownershipAuthorizationService = ownershipAuthorizationService;
		this.doctorPhotoStorageService = doctorPhotoStorageService;
	}

	@Override
	public Doctor uploadDoctorPhoto(Long doctorId, MultipartFile photo) {
		ownershipAuthorizationService.requireDoctorOwnership(doctorId);
		ownershipAuthorizationService.requireVerifiedDoctorAccess();
		Doctor doctor = requireDoctor(doctorId);
		try {
			DoctorPhotoStorageService.StoredPhoto storedPhoto = doctorPhotoStorageService.store(photo);
			doctor.setPhotoFileName(storedPhoto.originalFileName());
			doctor.setPhotoStoragePath(storedPhoto.storagePath());
			return doctorRepository.save(doctor);
		} catch (IOException exception) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to store doctor photo right now");
		}
	}

	@Override
	public Resource loadDoctorPhoto(Long doctorId) throws IOException {
		Doctor doctor = requireDoctor(doctorId);
		if (doctor.getPhotoStoragePath() == null || doctor.getPhotoStoragePath().isBlank()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor photo not found");
		}
		try {
			Path path = doctorPhotoStorageService.resolve(doctor.getPhotoStoragePath());
			if (!Files.exists(path)) {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor photo file not found");
			}
			Resource resource = new UrlResource(path.toUri());
			if (!resource.exists() || !resource.isReadable()) {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor photo file is not readable");
			}
			return resource;
		} catch (MalformedURLException exception) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to load doctor photo");
		}
	}

	@Override
	public String getDoctorPhotoFileName(Long doctorId) {
		return requireDoctor(doctorId).getPhotoFileName();
	}

	private Doctor requireDoctor(Long doctorId) {
		Doctor doctor = doctorRepository.findDoctorById(doctorId);
		if (doctor == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found with id: " + doctorId);
		}
		return doctor;
	}
}
