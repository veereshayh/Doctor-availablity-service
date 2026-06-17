package com.doctoravailability.doctor.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class HospitalRequestDto {

	@JsonAlias("HospitalName")
	@NotBlank(message = "hospitalName is required")
	@Size(min = 2, max = 100, message = "hospitalName must be between 2 and 100 characters")
	private String hospitalName;

	@JsonAlias("Address")
	@NotBlank(message = "address is required")
	@Size(min = 5, max = 255, message = "address must be between 5 and 255 characters")
	private String address;

	@JsonAlias("City")
	@NotBlank(message = "city is required")
	@Size(min = 2, max = 100, message = "city must be between 2 and 100 characters")
	private String city;

	public String getHospitalName() {
		return hospitalName;
	}

	public void setHospitalName(String hospitalName) {
		this.hospitalName = hospitalName;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}
}
