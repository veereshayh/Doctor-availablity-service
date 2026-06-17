package com.doctoravailability.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorWeeklyScheduleResponseDto {

	private Long id;
	private Long doctorId;
	private String dayOfWeek;
	private LocalTime startTime;
	private LocalTime endTime;
	private boolean active;
	private String patientMessage;
	private LocalDateTime updatedAt;
	private String updatedBy;
}
