package com.doctoravailability.availability.service;

import java.time.LocalDateTime;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.availability.dto.AppointmentBookingRequestDto;
import com.doctoravailability.availability.model.Appointment;
import com.doctoravailability.availability.repo.AppointmentRepository;
import com.doctoravailability.availability.repo.DoctorAvailabilityRepository;

@Service
public class AppointmentServiceImpl implements AppointmentService {

	private final AppointmentRepository appointmentRepository;
	private final DoctorAvailabilityRepository doctorAvailabilityRepository;

	public AppointmentServiceImpl(AppointmentRepository appointmentRepository,
			DoctorAvailabilityRepository doctorAvailabilityRepository) {
		this.appointmentRepository = appointmentRepository;
		this.doctorAvailabilityRepository = doctorAvailabilityRepository;
	}

	@Override
	@Transactional
	public Appointment bookAppointment(AppointmentBookingRequestDto request) {
		validateTimeRange(request);
		doctorAvailabilityRepository.findAvailableSlotsForUpdate(request.doctorId(), request.appointmentDate(),
				request.startTime(), request.endTime()).stream().findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
						"Doctor is not available for the selected appointment time."));

		if (appointmentRepository.existsOverlappingAppointment(request.doctorId(), request.appointmentDate(),
				request.startTime(), request.endTime())) {
			throw slotAlreadyBooked();
		}

		try {
			return appointmentRepository.saveAndFlush(toAppointment(request));
		}
		catch (DataIntegrityViolationException exception) {
			throw slotAlreadyBooked();
		}
	}

	private void validateTimeRange(AppointmentBookingRequestDto request) {
		if (!request.endTime().isAfter(request.startTime())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End time must be after start time.");
		}
	}

	private Appointment toAppointment(AppointmentBookingRequestDto request) {
		Appointment appointment = new Appointment();
		appointment.setPatientId(request.patientId());
		appointment.setPatientName(request.patientName());
		appointment.setDoctorId(request.doctorId());
		appointment.setAppointmentDate(request.appointmentDate());
		appointment.setStartTime(request.startTime());
		appointment.setEndTime(request.endTime());
		appointment.setAppointmentStatus("BOOKED");
		appointment.setPatientMessage(request.patientMessage());
		appointment.setCreatedAt(LocalDateTime.now());
		return appointment;
	}

	private ResponseStatusException slotAlreadyBooked() {
		return new ResponseStatusException(HttpStatus.CONFLICT,
				"This appointment slot was just booked. Please choose another time.");
	}
}
