package com.doctoravailability.notification.repo;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.doctoravailability.notification.model.PatientSubscription;

public interface PatientSubscriptionRepository extends JpaRepository<PatientSubscription, Long> {

	@Query("""
			SELECT subscription
			FROM PatientSubscription subscription
			WHERE subscription.patientId = :patientId
			AND (:active IS NULL OR subscription.active = :active)
			AND (:requiredDate IS NULL OR subscription.requiredDate = :requiredDate)
			AND (:doctorId IS NULL OR subscription.doctorId = :doctorId)
			AND (:doctorName IS NULL OR LOWER(subscription.doctorName) LIKE LOWER(CONCAT('%', :doctorName, '%')))
			AND (:hospitalName IS NULL OR LOWER(subscription.hospitalName) LIKE LOWER(CONCAT('%', :hospitalName, '%')))
			AND (:specilazation IS NULL OR LOWER(subscription.specilazation) LIKE LOWER(CONCAT('%', :specilazation, '%')))
			AND (:city IS NULL OR LOWER(subscription.city) LIKE LOWER(CONCAT('%', :city, '%')))
			""")
	Page<PatientSubscription> findByPatientAndSearchFilters(
			@Param("patientId") Long patientId,
			@Param("active") Boolean active,
			@Param("requiredDate") LocalDate requiredDate,
			@Param("doctorId") Long doctorId,
			@Param("doctorName") String doctorName,
			@Param("hospitalName") String hospitalName,
			@Param("specilazation") String specilazation,
			@Param("city") String city,
			Pageable pageable);

	@Query("""
			SELECT subscription
			FROM PatientSubscription subscription
			WHERE subscription.active = true
			AND (subscription.requiredDate IS NULL OR subscription.requiredDate = :availableDate)
			""")
	List<PatientSubscription> findActiveForAvailabilityDate(@Param("availableDate") LocalDate availableDate);

	long countByActiveTrue();
}
