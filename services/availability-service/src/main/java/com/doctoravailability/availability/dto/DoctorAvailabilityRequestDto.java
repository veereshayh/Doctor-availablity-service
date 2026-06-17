package com.doctoravailability.availability.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DoctorAvailabilityRequestDto {

	private Long doctorId;

	@Size(min = 2, max = 100, message = "doctorName must be between 2 and 100 characters")
	private String doctorName;

	@Size(min = 2, max = 100, message = "specilazation must be between 2 and 100 characters")
	private String specilazation;

	@Size(min = 2, max = 100, message = "hospitalName must be between 2 and 100 characters")
	private String hospitalName;

	@NotNull(message = "availableDate is required")
	@FutureOrPresent(message = "availableDate must be today or in the future")
	private LocalDate availableDate;

	@NotNull(message = "startTime is required")
	private LocalTime startTime;

	@NotNull(message = "endTime is required")
	private LocalTime endTime;

	private String availabilityStatus;

	@Size(max = 500, message = "patientMessage must not exceed 500 characters")
	private String patientMessage;

	@Size(min = 2, max = 100, message = "updatedBy must be between 2 and 100 characters")
	private String updatedBy;

	public Long getDoctorId() {
		return doctorId;
	}

	public void setDoctorId(Long doctorId) {
		this.doctorId = doctorId;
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

	public LocalDate getAvailableDate() {
		return availableDate;
	}

	public void setAvailableDate(LocalDate availableDate) {
		this.availableDate = availableDate;
	}

	public LocalTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalTime startTime) {
		this.startTime = startTime;
	}

	public LocalTime getEndTime() {
		return endTime;
	}

	public void setEndTime(LocalTime endTime) {
		this.endTime = endTime;
	}

	public String getAvailabilityStatus() {
		return availabilityStatus;
	}

	public void setAvailabilityStatus(String availabilityStatus) {
		this.availabilityStatus = availabilityStatus;
	}

	public String getPatientMessage() {
		return patientMessage;
	}

	public void setPatientMessage(String patientMessage) {
		this.patientMessage = patientMessage;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	@AssertTrue(message = "endTime must be after startTime")
	public boolean isValidTimeRange() {
		if (startTime == null || endTime == null) {
			return true;
		}
		return endTime.isAfter(startTime);
	}
}
