package com.doctoravailability.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.doctoravailability.dto.PatientSubscriptionRequestDto;
import com.doctoravailability.model.PatientSubscription;

public interface PatientSubscriptionService {

	Page<PatientSubscription> findAllSubscriptions(Boolean active, LocalDate requiredDate, Long doctorId,
			String hospitalName, String specilazation, String city, Pageable pageable);

	PatientSubscription addSubscription(PatientSubscriptionRequestDto patientSubscriptionRequestDto);

	PatientSubscription findSubscriptionById(Long id);

	Page<PatientSubscription> findSubscriptionsByPatientId(Long patientId, Boolean active, LocalDate requiredDate,
			Long doctorId, String hospitalName, String specilazation, String city, Pageable pageable);

	List<PatientSubscription> findActiveSubscriptionsByDate(LocalDate requiredDate);

	PatientSubscription updateSubscription(Long id, PatientSubscriptionRequestDto patientSubscriptionRequestDto);

	void deleteSubscription(Long id);
}
