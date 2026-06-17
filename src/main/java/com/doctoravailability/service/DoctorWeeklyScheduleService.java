package com.doctoravailability.service;

import java.util.List;

import com.doctoravailability.dto.DoctorWeeklyScheduleRequestDto;
import com.doctoravailability.model.DoctorWeeklySchedule;

public interface DoctorWeeklyScheduleService {

	List<DoctorWeeklySchedule> findMyWeeklySchedule();

	DoctorWeeklySchedule saveMyWeeklySchedule(DoctorWeeklyScheduleRequestDto requestDto);
}
