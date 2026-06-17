package com.doctoravailability.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "doctor_availability")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorAvailability {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@NotNull(message = "doctorId is required")
	@Column(name = "doctor_id")
	private Long doctorId;
	@NotBlank(message = "doctorName is required")
	@Column(name = "doctor_name")
	private String doctorName;
	@NotBlank(message = "specilazation is required")
	private String specilazation;
	@NotBlank(message = "hospitalName is required")
	@Column(name = "hospital_name")
	private String hospitalName;
	@NotNull(message = "availableDate is required")
	@FutureOrPresent(message = "availableDate must be today or in the future")
	@Column(name = "available_date")
	private LocalDate availableDate;
	@NotNull(message = "startTime is required")
	@Column(name = "start_time")
	private LocalTime startTime;
	@NotNull(message = "endTime is required")
	@Column(name = "end_time")
	private LocalTime endTime;
	@NotBlank(message = "availabilityStatus is required")
	@Column(name = "availability_status")
	private String availabilityStatus;
	@Column(name = "patient_message")
	private String patientMessage;
	@Column(name = "last_updated_time")
	private LocalDateTime lastUpdatedTime;
	@NotBlank(message = "updatedBy is required")
	@Column(name = "updated_by")
	private String updatedBy;
	@ManyToOne
	@JoinColumn(name = "doctor_id", referencedColumnName = "doctor_id", insertable = false, updatable = false)
	private Doctor doctor;
}
