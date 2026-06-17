package com.doctoravailability.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "patient_subscription")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientSubscription {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@NotNull(message = "patientId is required")
	@Column(name = "patient_id")
	private Long patientId;
	@Column(name = "doctor_id")
	private Long doctorId;
	@Column(name = "hospital_name")
	private String hospitalName;
	@NotBlank(message = "specilazation is required")
	private String specilazation;
	@NotBlank(message = "city is required")
	private String city;
	@Column(name = "required_date")
	private LocalDate requiredDate;
	private boolean active;
	@ManyToOne
	@JoinColumn(name = "patient_id", referencedColumnName = "id", insertable = false, updatable = false)
	private Patient patient;
	@ManyToOne
	@JoinColumn(name = "doctor_id", referencedColumnName = "doctor_id", insertable = false, updatable = false)
	private Doctor doctor;
}
