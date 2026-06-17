package com.doctoravailability.service;

import java.util.List;

import org.springframework.core.io.Resource;

import com.doctoravailability.dto.DoctorVerificationReviewDto;

public interface DoctorVerificationService {

	List<DoctorVerificationReviewDto> findPendingDoctorVerifications();

	DoctorVerificationReviewDto approveDoctor(Long authUserId, String adminUsername, String verificationNotes);

	DoctorVerificationReviewDto rejectDoctor(Long authUserId, String adminUsername, String verificationNotes);

	Resource loadDoctorCertificate(Long authUserId);

	String getCertificateFileName(Long authUserId);
}
