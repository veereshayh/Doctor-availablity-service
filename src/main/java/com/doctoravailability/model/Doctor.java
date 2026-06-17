package com.doctoravailability.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "doctor")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Doctor {

	@Id
	@Column(name = "doctor_id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@NotBlank(message = "doctorName is required")
	@Column(name = "doctor_name")
	private String doctorName;
	@NotBlank(message = "specilazation is required")
	private String specilazation;
	@NotBlank(message = "hospitalName is required")
	@Column(name = "hospital_name")
	private String hospitalName;
	@NotBlank(message = "city is required")
	private String city;
	@Column(name = "hospital_id")
	private Long hospitalId;
	@Column(name = "photo_file_name")
	private String photoFileName;
	@Column(name = "photo_storage_path")
	private String photoStoragePath;
	@ManyToOne
	@JoinColumn(name = "hospital_id", referencedColumnName = "id", insertable = false, updatable = false)
	private Hospital hospital;
	@OneToMany(mappedBy = "doctor")
	private List<DoctorAvailability> availabilities = new ArrayList<>();
	@OneToMany(mappedBy = "doctor")
	private List<PatientSubscription> subscriptions = new ArrayList<>();
}
