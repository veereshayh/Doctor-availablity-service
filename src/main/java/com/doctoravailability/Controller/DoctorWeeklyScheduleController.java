package com.doctoravailability.Controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.dto.DoctorWeeklyScheduleRequestDto;
import com.doctoravailability.dto.DoctorWeeklyScheduleResponseDto;
import com.doctoravailability.mapper.ApiMapper;
import com.doctoravailability.service.DoctorWeeklyScheduleService;

@RestController
@RequestMapping("/doctor-weekly-schedule")
public class DoctorWeeklyScheduleController {

	@Autowired
	private DoctorWeeklyScheduleService doctorWeeklyScheduleService;

	@GetMapping("/")
	public ResponseEntity<List<DoctorWeeklyScheduleResponseDto>> findMyWeeklySchedule() {
		return ResponseEntity.ok(doctorWeeklyScheduleService.findMyWeeklySchedule().stream()
				.map(ApiMapper::toDoctorWeeklyScheduleResponse).toList());
	}

	@PostMapping("/")
	public ResponseEntity<DoctorWeeklyScheduleResponseDto> saveMyWeeklySchedule(
			@Valid @RequestBody DoctorWeeklyScheduleRequestDto requestDto) {
		return ResponseEntity.ok(
				ApiMapper.toDoctorWeeklyScheduleResponse(doctorWeeklyScheduleService.saveMyWeeklySchedule(requestDto)));
	}
}
