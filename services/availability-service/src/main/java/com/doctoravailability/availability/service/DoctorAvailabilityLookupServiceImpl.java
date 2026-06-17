package com.doctoravailability.availability.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.doctoravailability.availability.AvailabilityApiMapper;
import com.doctoravailability.availability.RequestCorrelationFilter;
import com.doctoravailability.availability.client.DoctorServiceClient.DoctorResponseDto;
import com.doctoravailability.availability.client.DoctorServiceClient.HospitalResponseDto;
import com.doctoravailability.availability.client.ResilientDoctorReadClient;
import com.doctoravailability.availability.dto.DoctorAvailabilityResponseDto;
import com.doctoravailability.availability.model.DoctorAvailability;
import com.doctoravailability.availability.model.DoctorWeeklySchedule;
import com.doctoravailability.availability.repo.DoctorAvailabilityRepository;
import com.doctoravailability.availability.repo.DoctorWeeklyScheduleRepository;

@Service
public class DoctorAvailabilityLookupServiceImpl implements DoctorAvailabilityLookupService {

	private final DoctorAvailabilityRepository doctorAvailabilityRepository;
	private final DoctorWeeklyScheduleRepository doctorWeeklyScheduleRepository;
	private final ResilientDoctorReadClient doctorReadClient;

	public DoctorAvailabilityLookupServiceImpl(DoctorAvailabilityRepository doctorAvailabilityRepository,
			DoctorWeeklyScheduleRepository doctorWeeklyScheduleRepository, ResilientDoctorReadClient doctorReadClient) {
		this.doctorAvailabilityRepository = doctorAvailabilityRepository;
		this.doctorWeeklyScheduleRepository = doctorWeeklyScheduleRepository;
		this.doctorReadClient = doctorReadClient;
	}

	@Override
	public DoctorAvailabilityResponseDto findAvailabilityByDoctorId(Long doctorId, LocalDate availableDate) {
		DoctorResponseDto doctor = doctorReadClient.findDoctorById(currentRequestId(), doctorId);
		return resolveAvailabilityForDoctor(doctor, availableDate);
	}

	@Override
	public Map<Long, DoctorAvailabilityResponseDto> findAvailableByDoctorIds(List<Long> doctorIds, LocalDate availableDate) {
		Map<Long, DoctorAvailabilityResponseDto> results = new LinkedHashMap<>();
		if (doctorIds == null || doctorIds.isEmpty()) {
			return results;
		}

		for (Long doctorId : doctorIds) {
			DoctorResponseDto doctor = doctorReadClient.findDoctorById(currentRequestId(), doctorId);
			DoctorAvailabilityResponseDto resolved = resolveAvailabilityForDoctor(doctor, availableDate);
			if (resolved != null) {
				results.putIfAbsent(doctorId, resolved);
			}
		}
		return results;
	}

	private DoctorAvailabilityResponseDto resolveAvailabilityForDoctor(DoctorResponseDto doctor, LocalDate availableDate) {
		List<DoctorAvailability> dateOverrides = doctorAvailabilityRepository.findByDoctorIdAndAvailableDate(doctor.id(),
				availableDate);
		if (!dateOverrides.isEmpty()) {
			return dateOverrides.stream()
					.filter(availability -> "available".equalsIgnoreCase(availability.getAvailabilityStatus()))
					.findFirst()
					.map(availability -> enrichAvailability(AvailabilityApiMapper.toResponse(availability), doctor))
					.orElse(null);
		}

		String dayOfWeek = DayOfWeek.from(availableDate).name();
		DoctorWeeklySchedule weeklySchedule = doctorWeeklyScheduleRepository
				.findByDoctorIdAndDayOfWeekIgnoreCase(doctor.id(), dayOfWeek).orElse(null);
		if (weeklySchedule != null) {
			if (!weeklySchedule.isActive()) {
				return null;
			}
			return defaultFromWeeklySchedule(doctor, weeklySchedule, availableDate);
		}

		return defaultAvailable(doctor, availableDate);
	}

	private DoctorAvailabilityResponseDto defaultFromWeeklySchedule(DoctorResponseDto doctor, DoctorWeeklySchedule schedule,
			LocalDate availableDate) {
		HospitalResponseDto hospital = doctorReadClient.findHospitalById(doctor.hospitalId());
		return new DoctorAvailabilityResponseDto(null, doctor.id(), doctor.doctorName(), doctor.specilazation(),
				doctor.hospitalName(), hospital != null ? hospital.address() : null, doctor.city(),
				buildPhotoUrl(doctor.id()), availableDate, schedule.getStartTime(), schedule.getEndTime(), "available",
				schedule.getPatientMessage(), schedule.getUpdatedAt(), schedule.getUpdatedBy());
	}

	private DoctorAvailabilityResponseDto defaultAvailable(DoctorResponseDto doctor, LocalDate availableDate) {
		HospitalResponseDto hospital = doctorReadClient.findHospitalById(doctor.hospitalId());
		return new DoctorAvailabilityResponseDto(null, doctor.id(), doctor.doctorName(), doctor.specilazation(),
				doctor.hospitalName(), hospital != null ? hospital.address() : null, doctor.city(),
				buildPhotoUrl(doctor.id()), availableDate, LocalTime.of(10, 0), LocalTime.of(17, 0), "available",
				"Doctor is available for this day.", null, "system");
	}

	private DoctorAvailabilityResponseDto enrichAvailability(DoctorAvailabilityResponseDto availability, DoctorResponseDto doctor) {
		HospitalResponseDto hospital = doctorReadClient.findHospitalById(doctor.hospitalId());
		return new DoctorAvailabilityResponseDto(availability.id(), doctor.id(), doctor.doctorName(), doctor.specilazation(),
				doctor.hospitalName(), hospital != null ? hospital.address() : null, doctor.city(), buildPhotoUrl(doctor.id()),
				availability.availableDate(), availability.startTime(), availability.endTime(),
				availability.availabilityStatus(), availability.patientMessage(), availability.lastUpdatedTime(),
				availability.updatedBy());
	}

	private String buildPhotoUrl(Long doctorId) {
		return "/patient/doctors/" + doctorId + "/photo";
	}

	private String currentRequestId() {
		String requestId = RequestCorrelationFilter.currentRequestId();
		return requestId == null ? "" : requestId;
	}
}
