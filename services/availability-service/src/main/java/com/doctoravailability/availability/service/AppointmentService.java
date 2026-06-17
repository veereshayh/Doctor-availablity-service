package com.doctoravailability.availability.service;

import com.doctoravailability.availability.dto.AppointmentBookingRequestDto;
import com.doctoravailability.availability.model.Appointment;

public interface AppointmentService {

	Appointment bookAppointment(AppointmentBookingRequestDto request);
}
