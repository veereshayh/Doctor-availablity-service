package com.doctoravailability.serviceimpl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.service.DoctorPhotoStorageService;

@Service
public class DoctorPhotoStorageServiceImpl implements DoctorPhotoStorageService {

	private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".png", ".jpg", ".jpeg");

	private final Path storageRoot;

	public DoctorPhotoStorageServiceImpl(
			@Value("${app.storage.doctor-photos-dir:uploads/doctor-photos}") String storageRoot) {
		this.storageRoot = Paths.get(storageRoot).toAbsolutePath().normalize();
	}

	@Override
	public StoredPhoto store(MultipartFile file) throws IOException {
		if (file == null || file.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Doctor photo is required");
		}

		String originalFileName = file.getOriginalFilename() != null
				? Paths.get(file.getOriginalFilename()).getFileName().toString()
				: "doctor-photo";
		String extension = extractExtension(originalFileName);
		if (!ALLOWED_EXTENSIONS.contains(extension)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Doctor photo must be a PNG, JPG, or JPEG file");
		}

		Files.createDirectories(storageRoot);
		String storedFileName = UUID.randomUUID() + extension;
		Path destination = storageRoot.resolve(storedFileName).normalize();
		if (!destination.startsWith(storageRoot)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid doctor photo path");
		}

		try (InputStream inputStream = file.getInputStream()) {
			Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
		}

		return new StoredPhoto(originalFileName, destination.toString());
	}

	@Override
	public Path resolve(String storagePath) {
		return Paths.get(storagePath).toAbsolutePath().normalize();
	}

	private String extractExtension(String fileName) {
		int extensionIndex = fileName.lastIndexOf('.');
		if (extensionIndex < 0) {
			return "";
		}
		return fileName.substring(extensionIndex).toLowerCase(Locale.ROOT);
	}
}
