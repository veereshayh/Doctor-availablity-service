package com.doctoravailability.repo;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.doctoravailability.model.DoctorAvailability;

@Repository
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

	List<DoctorAvailability> findByDoctorIdAndAvailableDateAndAvailabilityStatusIgnoreCase(Long doctorId,
			LocalDate availableDate, String availabilityStatus);

	long countDistinctByAvailableDateAndAvailabilityStatusIgnoreCase(LocalDate availableDate, String availabilityStatus);

	List<DoctorAvailability> findByAvailableDateAndAvailabilityStatusIgnoreCase(LocalDate availableDate, String availabilityStatus);
}
