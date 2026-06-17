package com.doctoravailability.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.doctoravailability.model.DoctorWeeklySchedule;

@Repository
public interface DoctorWeeklyScheduleRepository extends JpaRepository<DoctorWeeklySchedule, Long> {

	List<DoctorWeeklySchedule> findByDoctorIdOrderByDayOfWeekAsc(Long doctorId);

	Optional<DoctorWeeklySchedule> findByDoctorIdAndDayOfWeekIgnoreCase(Long doctorId, String dayOfWeek);
}
