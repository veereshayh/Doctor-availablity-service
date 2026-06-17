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
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;


@Entity
@Table(name = "hospital")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "doctors")
@EqualsAndHashCode(of = "id")
public class Hospital {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	@NotBlank(message = "HospitalName is required")
	@Column(name = "hospital_name")
	private String hospitalName;
	@NotBlank(message = "Address is required")
	@Column(name = "address")
	private String address;
	@NotBlank(message = "City is required")
	@Column(name = "city")
	private String city;
	@OneToMany(mappedBy = "hospital")
	private List<Doctor> doctors = new ArrayList<>();
	

	
	

}
