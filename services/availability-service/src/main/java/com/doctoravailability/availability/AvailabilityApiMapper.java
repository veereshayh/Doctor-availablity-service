package com.doctoravailability.availability;

import com.doctoravailability.availability.dto.DoctorAvailabilityResponseDto;
import com.doctoravailability.availability.dto.DoctorWeeklyScheduleResponseDto;
import com.doctoravailability.availability.model.DoctorAvailability;
import com.doctoravailability.availability.model.DoctorWeeklySchedule;

public final class AvailabilityApiMapper {

	private AvailabilityApiMapper() {
	}

	public static DoctorAvailabilityResponseDto toResponse(DoctorAvailability availability) {
		return new DoctorAvailabilityResponseDto(
				availability.getId(),
				availability.getDoctorId(),
				availability.getDoctorName(),
				availability.getSpecilazation(),
				availability.getHospitalName(),
				null,
				null,
				null,
				availability.getAvailableDate(),
				availability.getStartTime(),
				availability.getEndTime(),
				availability.getAvailabilityStatus(),
				availability.getPatientMessage(),
				availability.getLastUpdatedTime(),
				availability.getUpdatedBy());
	}

	public static DoctorWeeklyScheduleResponseDto toResponse(DoctorWeeklySchedule schedule) {
		return new DoctorWeeklyScheduleResponseDto(schedule.getId(), schedule.getDoctorId(), schedule.getDayOfWeek(),
				schedule.getStartTime(), schedule.getEndTime(), schedule.isActive(), schedule.getPatientMessage(),
				schedule.getUpdatedAt(), schedule.getUpdatedBy());
	}
}
