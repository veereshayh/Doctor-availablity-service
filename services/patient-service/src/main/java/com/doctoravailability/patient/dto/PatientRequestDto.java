package com.doctoravailability.patient.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class PatientRequestDto {

	@NotBlank(message = "patientName is required")
	@Size(min = 2, max = 100, message = "patientName must be between 2 and 100 characters")
	private String patientName;

	@NotBlank(message = "mobileNumber is required")
	@Pattern(regexp = "^[0-9]{10}$", message = "mobileNumber must be 10 digits")
	private String mobileNumber;

	@NotBlank(message = "email is required")
	@Email(message = "email must be valid")
	@Size(max = 254, message = "email must not exceed 254 characters")
	private String email;

	@NotBlank(message = "city is required")
	@Size(min = 2, max = 100, message = "city must be between 2 and 100 characters")
	private String city;

	@NotBlank(message = "preferredNotificationType is required")
	@Pattern(regexp = "^(?i)(SMS|EMAIL|PUSH)$", message = "preferredNotificationType must be SMS, EMAIL, or PUSH")
	private String preferredNotificationType;

	private boolean notificationEnabled;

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

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getPreferredNotificationType() {
		return preferredNotificationType;
	}

	public void setPreferredNotificationType(String preferredNotificationType) {
		this.preferredNotificationType = preferredNotificationType;
	}

	public boolean isNotificationEnabled() {
		return notificationEnabled;
	}

	public void setNotificationEnabled(boolean notificationEnabled) {
		this.notificationEnabled = notificationEnabled;
	}
}
