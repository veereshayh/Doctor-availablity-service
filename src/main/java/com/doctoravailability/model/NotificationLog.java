package com.doctoravailability.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "notification_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(name = "patient_id")
	private Long patientId;
	@Column(name = "patient_name")
	private String patientName;
	@Column(name = "notification_type")
	private String notificationType;
	@Column(name = "notification_status")
	private String notificationStatus;
	@Column(name = "recipient_address")
	private String recipientAddress;
	@Column(name = "message", length = 2000)
	private String message;
	@Column(name = "doctor_id")
	private Long doctorId;
	@Column(name = "hospital_name")
	private String hospitalName;
	private String specilazation;
	private String city;
	@Column(name = "available_date")
	private LocalDate availableDate;
	@Column(name = "sent_at")
	private LocalDateTime sentAt;
	@Column(name = "read_at")
	private LocalDateTime readAt;
	@ManyToOne
	@JoinColumn(name = "patient_id", referencedColumnName = "id", insertable = false, updatable = false)
	private Patient patient;
	@ManyToOne
	@JoinColumn(name = "doctor_id", referencedColumnName = "doctor_id", insertable = false, updatable = false)
	private Doctor doctor;
}
