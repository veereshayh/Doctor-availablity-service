package com.doctoravailability.doctor.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.doctor.model.Doctor;
import com.doctoravailability.doctor.repo.DoctorRepository;

@Service
public class DoctorPhotoServiceImpl implements DoctorPhotoService {

	private final DoctorRepository doctorRepository;
	private final Path photoDirectory;

	public DoctorPhotoServiceImpl(DoctorRepository doctorRepository,
			@Value("${app.storage.doctor-photos-dir}") String photoDirectory) {
		this.doctorRepository = doctorRepository;
		this.photoDirectory = Path.of(photoDirectory);
	}

	@Override
	@CacheEvict(cacheNames = { "doctorById", "doctorsByName", "doctorsByHospital" }, allEntries = true)
	public Doctor uploadDoctorPhoto(Long doctorId, MultipartFile photo) {
		if (photo == null || photo.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "photo is required");
		}
		String originalName = photo.getOriginalFilename() == null ? "doctor-photo" : photo.getOriginalFilename();
		String extension = resolveImageExtension(originalName);
		Doctor doctor = doctorRepository.findById(doctorId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found with id: " + doctorId));
		try {
			Files.createDirectories(photoDirectory);
			String storedName = "doctor-" + doctorId + "-" + UUID.randomUUID() + extension;
			Path target = photoDirectory.resolve(storedName).normalize();
			Files.copy(photo.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
			doctor.setPhotoFileName(originalName);
			doctor.setPhotoStoragePath(target.toString());
			return doctorRepository.save(doctor);
		} catch (IOException exception) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to store doctor photo", exception);
		}
	}

	@Override
	public Resource loadDoctorPhoto(Long doctorId) throws IOException {
		Doctor doctor = doctorRepository.findById(doctorId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found with id: " + doctorId));
		if (doctor.getPhotoStoragePath() == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor photo not found");
		}
		Resource resource = new UrlResource(Path.of(doctor.getPhotoStoragePath()).toUri());
		if (!resource.exists() || !resource.isReadable()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor photo not found");
		}
		return resource;
	}

	@Override
	public String getDoctorPhotoFileName(Long doctorId) {
		return doctorRepository.findById(doctorId).map(Doctor::getPhotoFileName).orElse(null);
	}

	private String resolveImageExtension(String fileName) {
		String lowerName = fileName.toLowerCase(Locale.ROOT);
		if (lowerName.endsWith(".png")) {
			return ".png";
		}
		if (lowerName.endsWith(".jpg")) {
			return ".jpg";
		}
		if (lowerName.endsWith(".jpeg")) {
			return ".jpeg";
		}
		throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "photo must be PNG, JPG, or JPEG");
	}
}
