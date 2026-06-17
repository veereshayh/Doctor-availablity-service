package com.doctoravailability.dto;

import java.time.LocalTime;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorWeeklyScheduleRequestDto {

	@NotBlank(message = "dayOfWeek is required")
	private String dayOfWeek;

	@NotNull(message = "startTime is required")
	private LocalTime startTime;

	@NotNull(message = "endTime is required")
	private LocalTime endTime;

	private boolean active = true;

	@Size(max = 500, message = "patientMessage must not exceed 500 characters")
	private String patientMessage;

	@AssertTrue(message = "endTime must be after startTime")
	public boolean isValidTimeRange() {
		if (startTime == null || endTime == null) {
			return true;
		}
		return endTime.isAfter(startTime);
	}
}
