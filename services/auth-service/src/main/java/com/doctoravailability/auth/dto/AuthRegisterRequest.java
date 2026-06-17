package com.doctoravailability.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class AuthRegisterRequest {

	@NotBlank(message = "username is required")
	@Size(min = 3, max = 50, message = "username must be between 3 and 50 characters")
	private String username;

	@NotBlank(message = "password is required")
	@Size(min = 6, max = 100, message = "password must be between 6 and 100 characters")
	private String password;

	@NotBlank(message = "role is required")
	@Pattern(regexp = "^(?i)(DOCTOR|PATIENT|ADMIN)$", message = "role must be DOCTOR, PATIENT, or ADMIN")
	private String role;

	@Positive(message = "doctorId must be a positive number")
	private Long doctorId;

	@Positive(message = "patientId must be a positive number")
	private Long patientId;

	@Size(min = 2, max = 100, message = "patientName must be between 2 and 100 characters")
	private String patientName;

	@Pattern(regexp = "^$|^[0-9]{10}$", message = "mobileNumber must be 10 digits")
	private String mobileNumber;

	@Email(message = "email must be valid")
	@Size(max = 254, message = "email must not exceed 254 characters")
	private String email;

	@Size(min = 2, max = 100, message = "doctorName must be between 2 and 100 characters")
	private String doctorName;

	@Size(min = 2, max = 100, message = "specilazation must be between 2 and 100 characters")
	private String specilazation;

	@Size(min = 2, max = 100, message = "hospitalName must be between 2 and 100 characters")
	private String hospitalName;

	@Size(min = 2, max = 100, message = "city must be between 2 and 100 characters")
	private String city;

	@Positive(message = "hospitalId must be a positive number")
	private Long hospitalId;

	@Pattern(regexp = "^$|^(?i)(SMS|EMAIL|PUSH)$", message = "preferredNotificationType must be SMS, EMAIL, or PUSH")
	private String preferredNotificationType;

	private Boolean notificationEnabled = true;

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

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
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

	public String getPatientName() {
		return patientName;
	}

	public void setPatientName(String patientName) {
		this.patientName = patientName;
	}

	public String getMobileNumber() {
		return mobileNumber;
	}

	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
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

	public String getPreferredNotificationType() {
		return preferredNotificationType;
	}

	public void setPreferredNotificationType(String preferredNotificationType) {
		this.preferredNotificationType = preferredNotificationType;
	}

	public Boolean getNotificationEnabled() {
		return notificationEnabled;
	}

	public void setNotificationEnabled(Boolean notificationEnabled) {
		this.notificationEnabled = notificationEnabled;
	}
}
