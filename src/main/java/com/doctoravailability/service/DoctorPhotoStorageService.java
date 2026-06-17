package com.doctoravailability.service;

import java.io.IOException;
import java.nio.file.Path;

import org.springframework.web.multipart.MultipartFile;

public interface DoctorPhotoStorageService {

	StoredPhoto store(MultipartFile file) throws IOException;

	Path resolve(String storagePath);

	record StoredPhoto(String originalFileName, String storagePath) {
	}
}
