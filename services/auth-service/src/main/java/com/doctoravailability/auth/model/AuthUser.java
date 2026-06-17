package com.doctoravailability.auth.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "auth_user", uniqueConstraints = @UniqueConstraint(columnNames = "username"))
public class AuthUser {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 50)
	private String username;

	@Column(nullable = false)
	private String password;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private UserRole role;

	@Column(name = "doctor_id")
	private Long doctorId;

	@Column(name = "patient_id")
	private Long patientId;

	@Column(nullable = false)
	private boolean enabled;

	@Column(name = "doctor_verified", nullable = false)
	private boolean doctorVerified;

	@Enumerated(EnumType.STRING)
	@Column(name = "doctor_verification_status", length = 20)
	private DoctorVerificationStatus doctorVerificationStatus;

	@Column(name = "doctor_certificate_file_name")
	private String doctorCertificateFileName;

	@Column(name = "doctor_certificate_storage_path")
	private String doctorCertificateStoragePath;

	@Column(name = "doctor_verification_notes")
	private String doctorVerificationNotes;

	@Column(name = "doctor_verified_at")
	private LocalDateTime doctorVerifiedAt;

	@Column(name = "doctor_verified_by")
	private String doctorVerifiedBy;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public UserRole getRole() {
		return role;
	}

	public void setRole(UserRole role) {
		this.role = role;
	}

	public Long getDoctorId() {
		return doctorId;
	}

	public void setDoctorId(Long doctorId) {
		this.doctorId = doctorId;
	}

	public Long getPatientId() {
		return patientId;
	}

	public void setPatientId(Long patientId) {
		this.patientId = patientId;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public boolean isDoctorVerified() {
		return doctorVerified;
	}

	public void setDoctorVerified(boolean doctorVerified) {
		this.doctorVerified = doctorVerified;
	}

	public DoctorVerificationStatus getDoctorVerificationStatus() {
		return doctorVerificationStatus;
	}

	public void setDoctorVerificationStatus(DoctorVerificationStatus doctorVerificationStatus) {
		this.doctorVerificationStatus = doctorVerificationStatus;
	}

	public String getDoctorCertificateFileName() {
		return doctorCertificateFileName;
	}

	public void setDoctorCertificateFileName(String doctorCertificateFileName) {
		this.doctorCertificateFileName = doctorCertificateFileName;
	}

	public String getDoctorCertificateStoragePath() {
		return doctorCertificateStoragePath;
	}

	public void setDoctorCertificateStoragePath(String doctorCertificateStoragePath) {
		this.doctorCertificateStoragePath = doctorCertificateStoragePath;
	}

	public String getDoctorVerificationNotes() {
		return doctorVerificationNotes;
	}

	public void setDoctorVerificationNotes(String doctorVerificationNotes) {
		this.doctorVerificationNotes = doctorVerificationNotes;
	}

	public LocalDateTime getDoctorVerifiedAt() {
		return doctorVerifiedAt;
	}

	public void setDoctorVerifiedAt(LocalDateTime doctorVerifiedAt) {
		this.doctorVerifiedAt = doctorVerifiedAt;
	}

	public String getDoctorVerifiedBy() {
		return doctorVerifiedBy;
	}

	public void setDoctorVerifiedBy(String doctorVerifiedBy) {
		this.doctorVerifiedBy = doctorVerifiedBy;
	}
}
