package com.doctoravailability.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Stores patient identity, contact information, and notification preferences.
 *
 * <p>The optional registration Saga ID identifies profiles created by a
 * distributed registration attempt so compensation cannot delete unrelated
 * patient records.</p>
 */
@Entity
@Table(name = "patient")
public class Patient {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "patient_name", nullable = false)
	private String patientName;

	@Column(name = "mobile_number", nullable = false)
	private String mobileNumber;

	@Column(nullable = false)
	private String email;

	@Column(nullable = false)
	private String city;

	@Column(name = "preferred_notification_type", nullable = false)
	private String preferredNotificationType;

	@Column(name = "notification_enabled", nullable = false)
	private boolean notificationEnabled;

	/** Saga ownership marker used for idempotent creation and compensation. */
	@Column(name = "registration_saga_id", unique = true, length = 36)
	private String registrationSagaId;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public String getRegistrationSagaId() {
		return registrationSagaId;
	}

	public void setRegistrationSagaId(String registrationSagaId) {
		this.registrationSagaId = registrationSagaId;
	}
}
