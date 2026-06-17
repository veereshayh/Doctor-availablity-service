package com.doctoravailability.serviceimpl;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.doctoravailability.dto.DoctorWeeklyScheduleRequestDto;
import com.doctoravailability.model.DoctorWeeklySchedule;
import com.doctoravailability.repo.DoctorWeeklyScheduleRepository;
import com.doctoravailability.security.OwnershipAuthorizationService;
import com.doctoravailability.service.DoctorWeeklyScheduleService;

@Service
public class DoctorWeeklyScheduleServiceImpl implements DoctorWeeklyScheduleService {

	@Autowired
	private DoctorWeeklyScheduleRepository doctorWeeklyScheduleRepository;

	@Autowired
	private OwnershipAuthorizationService ownershipAuthorizationService;

	@Override
	public List<DoctorWeeklySchedule> findMyWeeklySchedule() {
		Long doctorId = ownershipAuthorizationService.requireCurrentUserDoctorId();
		return doctorWeeklyScheduleRepository.findByDoctorIdOrderByDayOfWeekAsc(doctorId).stream()
				.sorted(Comparator.comparingInt(schedule -> DayOfWeek.valueOf(schedule.getDayOfWeek()).getValue()))
				.toList();
	}

	@Override
	public DoctorWeeklySchedule saveMyWeeklySchedule(DoctorWeeklyScheduleRequestDto requestDto) {
		ownershipAuthorizationService.requireVerifiedDoctorAccess();
		Long doctorId = ownershipAuthorizationService.requireCurrentUserDoctorId();
		String dayOfWeek = normalizeDayOfWeek(requestDto.getDayOfWeek());
		DoctorWeeklySchedule schedule = doctorWeeklyScheduleRepository
				.findByDoctorIdAndDayOfWeekIgnoreCase(doctorId, dayOfWeek)
				.orElseGet(DoctorWeeklySchedule::new);

		schedule.setDoctorId(doctorId);
		schedule.setDayOfWeek(dayOfWeek);
		schedule.setStartTime(requestDto.getStartTime());
		schedule.setEndTime(requestDto.getEndTime());
		schedule.setActive(requestDto.isActive());
		schedule.setPatientMessage(requestDto.getPatientMessage());
		schedule.setUpdatedAt(LocalDateTime.now());
		schedule.setUpdatedBy(ownershipAuthorizationService.getCurrentAuthUser().getUsername());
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
