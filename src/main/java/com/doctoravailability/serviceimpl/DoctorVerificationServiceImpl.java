package com.doctoravailability.serviceimpl;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.dto.DoctorVerificationReviewDto;
import com.doctoravailability.model.AuthUser;
import com.doctoravailability.model.Doctor;
import com.doctoravailability.model.DoctorVerificationStatus;
import com.doctoravailability.model.UserRole;
import com.doctoravailability.repo.AuthUserRepository;
import com.doctoravailability.repo.DoctorRepository;
import com.doctoravailability.service.DoctorCertificateStorageService;
import com.doctoravailability.service.DoctorVerificationService;

@Service
public class DoctorVerificationServiceImpl implements DoctorVerificationService {

	private final AuthUserRepository authUserRepository;
	private final DoctorRepository doctorRepository;
	private final DoctorCertificateStorageService doctorCertificateStorageService;

	public DoctorVerificationServiceImpl(AuthUserRepository authUserRepository, DoctorRepository doctorRepository,
			DoctorCertificateStorageService doctorCertificateStorageService) {
		this.authUserRepository = authUserRepository;
		this.doctorRepository = doctorRepository;
		this.doctorCertificateStorageService = doctorCertificateStorageService;
	}

	@Override
	public List<DoctorVerificationReviewDto> findPendingDoctorVerifications() {
		return authUserRepository.findByRoleAndDoctorVerificationStatusOrderByIdAsc(UserRole.DOCTOR,
				DoctorVerificationStatus.PENDING).stream().map(this::toReviewDto).toList();
	}

	@Override
	public DoctorVerificationReviewDto approveDoctor(Long authUserId, String adminUsername, String verificationNotes) {
		AuthUser doctorUser = requireDoctorAuthUser(authUserId);
		doctorUser.setDoctorVerified(true);
		doctorUser.setDoctorVerificationStatus(DoctorVerificationStatus.APPROVED);
		doctorUser.setDoctorVerificationNotes(normalizeNotes(verificationNotes, "Doctor certificate approved."));
		doctorUser.setDoctorVerifiedAt(LocalDateTime.now());
		doctorUser.setDoctorVerifiedBy(adminUsername);
		return toReviewDto(authUserRepository.save(doctorUser));
	}

	@Override
	public DoctorVerificationReviewDto rejectDoctor(Long authUserId, String adminUsername, String verificationNotes) {
		AuthUser doctorUser = requireDoctorAuthUser(authUserId);
		doctorUser.setDoctorVerified(false);
		doctorUser.setDoctorVerificationStatus(DoctorVerificationStatus.REJECTED);
		doctorUser.setDoctorVerificationNotes(normalizeNotes(verificationNotes,
				"Doctor certificate rejected. Please contact admin."));
		doctorUser.setDoctorVerifiedAt(LocalDateTime.now());
		doctorUser.setDoctorVerifiedBy(adminUsername);
		return toReviewDto(authUserRepository.save(doctorUser));
	}

	@Override
	public Resource loadDoctorCertificate(Long authUserId) {
		AuthUser doctorUser = requireDoctorAuthUser(authUserId);
		if (doctorUser.getDoctorCertificateStoragePath() == null || doctorUser.getDoctorCertificateStoragePath().isBlank()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor certificate not found");
		}
		try {
			Path path = doctorCertificateStorageService.resolve(doctorUser.getDoctorCertificateStoragePath());
			if (!Files.exists(path)) {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor certificate file not found");
			}
			Resource resource = new UrlResource(path.toUri());
			if (!resource.exists() || !resource.isReadable()) {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor certificate file is not readable");
			}
			return resource;
		} catch (MalformedURLException exception) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to load doctor certificate");
		}
	}

	@Override
	public String getCertificateFileName(Long authUserId) {
		return requireDoctorAuthUser(authUserId).getDoctorCertificateFileName();
	}

	private AuthUser requireDoctorAuthUser(Long authUserId) {
		AuthUser authUser = authUserRepository.findById(authUserId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor login account not found"));
		if (authUser.getRole() != UserRole.DOCTOR) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected account is not a doctor account");
		}
		return authUser;
	}

	private DoctorVerificationReviewDto toReviewDto(AuthUser authUser) {
		Doctor doctor = authUser.getDoctorId() != null ? doctorRepository.findDoctorById(authUser.getDoctorId()) : null;
		return new DoctorVerificationReviewDto(authUser.getId(), authUser.getDoctorId(), authUser.getUsername(),
				doctor != null ? doctor.getDoctorName() : null, doctor != null ? doctor.getHospitalName() : null,
				doctor != null ? doctor.getCity() : null, authUser.getDoctorVerificationStatus(),
				authUser.isDoctorVerified(), authUser.getDoctorCertificateFileName(),
				authUser.getDoctorVerificationNotes(), authUser.getDoctorVerifiedAt(), authUser.getDoctorVerifiedBy());
	}

	private String normalizeNotes(String verificationNotes, String fallback) {
		return verificationNotes == null || verificationNotes.isBlank() ? fallback : verificationNotes.trim();
	}
}
