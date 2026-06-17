package com.doctoravailability.doctor.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class DoctorRequestDto {

	@NotBlank(message = "doctorName is required")
	@Size(min = 2, max = 100, message = "doctorName must be between 2 and 100 characters")
	private String doctorName;

	@NotBlank(message = "specilazation is required")
	@Size(min = 2, max = 100, message = "specilazation must be between 2 and 100 characters")
	private String specilazation;

	@Size(min = 2, max = 100, message = "hospitalName must be between 2 and 100 characters")
	private String hospitalName;

	@Size(min = 2, max = 100, message = "city must be between 2 and 100 characters")
	private String city;

	@Positive(message = "hospitalId must be a positive number")
	private Long hospitalId;

	@AssertTrue(message = "Either hospitalId or both hospitalName and city are required")
	public boolean isHospitalReferenceValid() {
		return hospitalId != null || (hospitalName != null && !hospitalName.isBlank() && city != null && !city.isBlank());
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
}
