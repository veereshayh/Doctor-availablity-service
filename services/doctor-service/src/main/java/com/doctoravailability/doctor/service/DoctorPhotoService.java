package com.doctoravailability.doctor.service;

import java.io.IOException;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import com.doctoravailability.doctor.model.Doctor;

public interface DoctorPhotoService {

	Doctor uploadDoctorPhoto(Long doctorId, MultipartFile photo);

	Resource loadDoctorPhoto(Long doctorId) throws IOException;

	String getDoctorPhotoFileName(Long doctorId);
}
