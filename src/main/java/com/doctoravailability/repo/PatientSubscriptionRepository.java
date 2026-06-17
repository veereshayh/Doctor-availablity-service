package com.doctoravailability.repo;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.doctoravailability.model.PatientSubscription;

@Repository
public interface PatientSubscriptionRepository extends JpaRepository<PatientSubscription, Long> {

	PatientSubscription findPatientSubscriptionById(Long id);

	List<PatientSubscription> findByPatientId(Long patientId);

	Page<PatientSubscription> findByPatientId(Long patientId, Pageable pageable);

	Page<PatientSubscription> findByPatientIdAndActive(Long patientId, boolean active, Pageable pageable);

	Page<PatientSubscription> findByPatientIdAndRequiredDate(Long patientId, LocalDate requiredDate, Pageable pageable);

	Page<PatientSubscription> findByPatientIdAndActiveAndRequiredDate(Long patientId, boolean active,
			LocalDate requiredDate, Pageable pageable);

	List<PatientSubscription> findByActiveTrueAndRequiredDate(LocalDate requiredDate);

	@Query("""
			SELECT subscription
			FROM PatientSubscription subscription
			WHERE subscription.patientId = :patientId
			AND (:active IS NULL OR subscription.active = :active)
			AND (:requiredDate IS NULL OR subscription.requiredDate = :requiredDate)
			AND (:doctorId IS NULL OR subscription.doctorId = :doctorId)
			AND (:hospitalName IS NULL OR LOWER(subscription.hospitalName) LIKE LOWER(CONCAT('%', :hospitalName, '%')))
			AND (:specilazation IS NULL OR LOWER(subscription.specilazation) LIKE LOWER(CONCAT('%', :specilazation, '%')))
			AND (:city IS NULL OR LOWER(subscription.city) LIKE LOWER(CONCAT('%', :city, '%')))
			""")
	Page<PatientSubscription> findByPatientAndSearchFilters(
			@Param("patientId") Long patientId,
			@Param("active") Boolean active,
			@Param("requiredDate") LocalDate requiredDate,
			@Param("doctorId") Long doctorId,
			@Param("hospitalName") String hospitalName,
			@Param("specilazation") String specilazation,
			@Param("city") String city,
			Pageable pageable);

	@Query("""
			SELECT subscription
			FROM PatientSubscription subscription
			WHERE subscription.active = true
			AND (subscription.requiredDate = :requiredDate OR subscription.requiredDate IS NULL)
			""")
	List<PatientSubscription> findActiveSubscriptionsForAvailabilityDate(@Param("requiredDate") LocalDate requiredDate);
}
