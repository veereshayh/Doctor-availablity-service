package com.doctoravailability.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "patient")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Patient {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@NotBlank(message = "patientName is required")
	@Column(name = "patient_name")
	private String patientName;
	@NotBlank(message = "mobileNumber is required")
	@Pattern(regexp = "^[0-9]{10}$", message = "mobileNumber must be 10 digits")
	@Column(name = "mobile_number")
	private String mobileNumber;
	@NotBlank(message = "email is required")
	@Email(message = "email must be valid")
	private String email;
	@NotBlank(message = "city is required")
	private String city;
	@NotBlank(message = "preferredNotificationType is required")
	@Column(name = "preferred_notification_type")
	private String preferredNotificationType;
	@Column(name = "notification_enabled")
	private boolean notificationEnabled;
	@OneToMany(mappedBy = "patient")
	private List<PatientSubscription> subscriptions = new ArrayList<>();
	@OneToMany(mappedBy = "patient")
	private List<NotificationLog> notificationLogs = new ArrayList<>();
}
