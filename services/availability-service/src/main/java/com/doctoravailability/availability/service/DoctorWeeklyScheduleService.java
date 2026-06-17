package com.doctoravailability.availability.service;

import java.util.List;

import com.doctoravailability.availability.dto.DoctorWeeklyScheduleRequestDto;
import com.doctoravailability.availability.model.DoctorWeeklySchedule;

public interface DoctorWeeklyScheduleService {

	List<DoctorWeeklySchedule> findMyWeeklySchedule(Long doctorId);

	DoctorWeeklySchedule saveMyWeeklySchedule(DoctorWeeklyScheduleRequestDto requestDto);
}
