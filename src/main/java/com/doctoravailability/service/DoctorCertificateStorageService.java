package com.doctoravailability.service;

import java.io.IOException;
import java.nio.file.Path;

import org.springframework.web.multipart.MultipartFile;

public interface DoctorCertificateStorageService {

	StoredCertificate store(MultipartFile file) throws IOException;

	Path resolve(String storagePath);

	record StoredCertificate(String originalFileName, String storagePath) {
	}
}
