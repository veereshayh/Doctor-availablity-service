package com.doctoravailability.availability.repo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.doctoravailability.availability.model.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

	boolean existsByDoctorIdAndAppointmentDateAndStartTimeAndEndTime(Long doctorId, LocalDate appointmentDate,
			LocalTime startTime, LocalTime endTime);

	@Query("""
			select case when count(appointment) > 0 then true else false end
			from Appointment appointment
			where appointment.doctorId = :doctorId
				and appointment.appointmentDate = :appointmentDate
				and appointment.appointmentStatus <> 'CANCELLED'
				and appointment.startTime < :endTime
				and appointment.endTime > :startTime
			""")
	boolean existsOverlappingAppointment(@Param("doctorId") Long doctorId,
			@Param("appointmentDate") LocalDate appointmentDate,
			@Param("startTime") LocalTime startTime,
			@Param("endTime") LocalTime endTime);

	Optional<Appointment> findByDoctorIdAndAppointmentDateAndStartTimeAndEndTime(Long doctorId,
			LocalDate appointmentDate, LocalTime startTime, LocalTime endTime);
}
