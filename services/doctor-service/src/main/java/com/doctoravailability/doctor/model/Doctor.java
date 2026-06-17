package com.doctoravailability.doctor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Stores the patient-facing doctor profile managed by doctor-service.
 *
 * <p>{@code registrationSagaId} is populated only for profiles created during
 * distributed registration and acts as the ownership key for safe rollback.</p>
 */
@Entity
@Table(name = "doctor")
public class Doctor {

	@Id
	@Column(name = "doctor_id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "doctor_name", nullable = false)
	private String doctorName;

	@Column(nullable = false)
	private String specilazation;

	@Column(name = "hospital_name", nullable = false)
	private String hospitalName;

	@Column(nullable = false)
	private String city;

	@Column(name = "hospital_id")
	private Long hospitalId;

	@Column(name = "photo_file_name")
	private String photoFileName;

	@Column(name = "photo_storage_path")
	private String photoStoragePath;

	@Column(name = "verification_status", nullable = false)
	private String verificationStatus = "PENDING";

	@Column(name = "verification_notes")
	private String verificationNotes;

	/** Saga ownership marker used for idempotent creation and compensation. */
	@Column(name = "registration_saga_id", unique = true, length = 36)
	private String registrationSagaId;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDoctorName() {
		return doctorName;
	}

	public void setDoctorName(String doctorName) {
		this.doctorName = doctorName;
	}

	public String getSpecilazation() {
		return specilazation;
	}

	public void setSpecilazation(String specilazation) {
		this.specilazation = specilazation;
	}

	public String getHospitalName() {
		return hospitalName;
	}

	public void setHospitalName(String hospitalName) {
		this.hospitalName = hospitalName;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public Long getHospitalId() {
		return hospitalId;
	}

	public void setHospitalId(Long hospitalId) {
		this.hospitalId = hospitalId;
	}

	public String getPhotoFileName() {
		return photoFileName;
	}

	public void setPhotoFileName(String photoFileName) {
		this.photoFileName = photoFileName;
	}

	public String getPhotoStoragePath() {
		return photoStoragePath;
	}

	public void setPhotoStoragePath(String photoStoragePath) {
		this.photoStoragePath = photoStoragePath;
	}

	public String getVerificationStatus() {
		return verificationStatus;
	}

	public void setVerificationStatus(String verificationStatus) {
		this.verificationStatus = verificationStatus;
	}

	public String getVerificationNotes() {
		return verificationNotes;
	}

	public void setVerificationNotes(String verificationNotes) {
		this.verificationNotes = verificationNotes;
	}

	public String getRegistrationSagaId() {
		return registrationSagaId;
	}

	public void setRegistrationSagaId(String registrationSagaId) {
		this.registrationSagaId = registrationSagaId;
	}
}
