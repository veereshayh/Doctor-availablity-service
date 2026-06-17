package com.doctoravailability.availability.dto;

import java.time.LocalTime;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DoctorWeeklyScheduleRequestDto {

	@NotNull(message = "doctorId is required")
	private Long doctorId;

	@NotBlank(message = "dayOfWeek is required")
	private String dayOfWeek;

	@NotNull(message = "startTime is required")
	private LocalTime startTime;

	@NotNull(message = "endTime is required")
	private LocalTime endTime;

	private boolean active = true;

	@Size(max = 500, message = "patientMessage must not exceed 500 characters")
	private String patientMessage;

	private String updatedBy;

	public Long getDoctorId() {
		return doctorId;
	}

	public void setDoctorId(Long doctorId) {
		this.doctorId = doctorId;
	}

	public String getDayOfWeek() {
		return dayOfWeek;
	}

	public void setDayOfWeek(String dayOfWeek) {
		this.dayOfWeek = dayOfWeek;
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

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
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
