package com.doctoravailability.availability.service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.availability.dto.DoctorWeeklyScheduleRequestDto;
import com.doctoravailability.availability.model.DoctorWeeklySchedule;
import com.doctoravailability.availability.repo.DoctorWeeklyScheduleRepository;

@Service
public class DoctorWeeklyScheduleServiceImpl implements DoctorWeeklyScheduleService {

	private final DoctorWeeklyScheduleRepository doctorWeeklyScheduleRepository;

	public DoctorWeeklyScheduleServiceImpl(DoctorWeeklyScheduleRepository doctorWeeklyScheduleRepository) {
		this.doctorWeeklyScheduleRepository = doctorWeeklyScheduleRepository;
	}

	@Override
	public List<DoctorWeeklySchedule> findMyWeeklySchedule(Long doctorId) {
		if (doctorId == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "doctorId is required");
		}
		return doctorWeeklyScheduleRepository.findByDoctorIdOrderByDayOfWeekAsc(doctorId).stream()
				.sorted(Comparator.comparingInt(schedule -> DayOfWeek.valueOf(schedule.getDayOfWeek()).getValue())).toList();
	}

	@Override
	public DoctorWeeklySchedule saveMyWeeklySchedule(DoctorWeeklyScheduleRequestDto requestDto) {
		String dayOfWeek = normalizeDayOfWeek(requestDto.getDayOfWeek());
		DoctorWeeklySchedule schedule = doctorWeeklyScheduleRepository
				.findByDoctorIdAndDayOfWeekIgnoreCase(requestDto.getDoctorId(), dayOfWeek)
				.orElseGet(DoctorWeeklySchedule::new);
		schedule.setDoctorId(requestDto.getDoctorId());
		schedule.setDayOfWeek(dayOfWeek);
		schedule.setStartTime(requestDto.getStartTime());
		schedule.setEndTime(requestDto.getEndTime());
		schedule.setActive(requestDto.isActive());
		schedule.setPatientMessage(requestDto.getPatientMessage());
		schedule.setUpdatedAt(LocalDateTime.now());
		schedule.setUpdatedBy(requestDto.getUpdatedBy() == null || requestDto.getUpdatedBy().isBlank() ? "doctor"
				: requestDto.getUpdatedBy().trim());
		return doctorWeeklyScheduleRepository.save(schedule);
	}

	private String normalizeDayOfWeek(String dayOfWeek) {
		try {
			return DayOfWeek.valueOf(dayOfWeek.trim().toUpperCase()).name();
		} catch (Exception exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"dayOfWeek must be MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, or SUNDAY");
		}
	}
}
