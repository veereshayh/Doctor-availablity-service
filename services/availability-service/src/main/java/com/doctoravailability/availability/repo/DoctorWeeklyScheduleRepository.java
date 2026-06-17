package com.doctoravailability.availability.repo;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.doctoravailability.availability.model.DoctorWeeklySchedule;

public interface DoctorWeeklyScheduleRepository extends JpaRepository<DoctorWeeklySchedule, Long> {

	List<DoctorWeeklySchedule> findByDoctorIdOrderByDayOfWeekAsc(Long doctorId);

	Optional<DoctorWeeklySchedule> findByDoctorIdAndDayOfWeekIgnoreCase(Long doctorId, String dayOfWeek);

	List<DoctorWeeklySchedule> findByDoctorIdInAndDayOfWeekIgnoreCase(Collection<Long> doctorIds, String dayOfWeek);
}
