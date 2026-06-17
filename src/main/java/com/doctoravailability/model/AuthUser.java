package com.doctoravailability.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "auth_user", uniqueConstraints = {
		@UniqueConstraint(columnNames = "username")
})
public class AuthUser {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String username;
	private String password;
	@Enumerated(EnumType.STRING)
	private UserRole role;
	@Column(name = "doctor_id")
	private Long doctorId;
	@Column(name = "patient_id")
	private Long patientId;
	private boolean enabled;
	@Column(name = "doctor_verified")
	private boolean doctorVerified;
	@Enumerated(EnumType.STRING)
	@Column(name = "doctor_verification_status")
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
	@OneToOne
	@JoinColumn(name = "doctor_id", referencedColumnName = "doctor_id", insertable = false, updatable = false)
	private Doctor doctor;
	@OneToOne
	@JoinColumn(name = "patient_id", referencedColumnName = "id", insertable = false, updatable = false)
	private Patient patient;
}
