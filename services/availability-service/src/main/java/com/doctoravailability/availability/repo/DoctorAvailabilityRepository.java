package com.doctoravailability.availability.repo;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.doctoravailability.availability.model.DoctorAvailability;

import jakarta.persistence.LockModeType;

public interface DoctorAvailabilityRepository extends JpaRepository<DoctorAvailability, Long> {

	DoctorAvailability findDoctorAvailabilityById(Long id);

	List<DoctorAvailability> findByDoctorId(Long doctorId);

	Page<DoctorAvailability> findByDoctorId(Long doctorId, Pageable pageable);

	Page<DoctorAvailability> findByDoctorIdAndAvailableDate(Long doctorId, LocalDate availableDate, Pageable pageable);

	Page<DoctorAvailability> findByDoctorIdAndAvailabilityStatusIgnoreCase(Long doctorId, String availabilityStatus,
			Pageable pageable);

	Page<DoctorAvailability> findByDoctorIdAndAvailableDateAndAvailabilityStatusIgnoreCase(Long doctorId,
			LocalDate availableDate, String availabilityStatus, Pageable pageable);

	List<DoctorAvailability> findByDoctorIdAndAvailableDate(Long doctorId, LocalDate availableDate);

	List<DoctorAvailability> findByDoctorIdInAndAvailableDate(Collection<Long> doctorIds, LocalDate availableDate);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			select availability from DoctorAvailability availability
			where availability.doctorId = :doctorId
				and availability.availableDate = :availableDate
				and availability.startTime <= :startTime
				and availability.endTime >= :endTime
				and lower(availability.availabilityStatus) = 'available'
			""")
	List<DoctorAvailability> findAvailableSlotsForUpdate(@Param("doctorId") Long doctorId,
			@Param("availableDate") LocalDate availableDate,
			@Param("startTime") java.time.LocalTime startTime,
			@Param("endTime") java.time.LocalTime endTime);

	long countByAvailableDate(LocalDate availableDate);

	long countByAvailableDateAndAvailabilityStatusIgnoreCase(LocalDate availableDate, String availabilityStatus);
}
