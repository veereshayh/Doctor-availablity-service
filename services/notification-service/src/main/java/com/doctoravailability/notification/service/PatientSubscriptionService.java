package com.doctoravailability.notification.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.doctoravailability.notification.dto.PatientSubscriptionRequestDto;
import com.doctoravailability.notification.model.PatientSubscription;

public interface PatientSubscriptionService {

	Page<PatientSubscription> findSubscriptions(Long patientId, Boolean active, LocalDate requiredDate, Long doctorId,
			String doctorName, String hospitalName, String specilazation, String city, Pageable pageable);

	PatientSubscription addSubscription(PatientSubscriptionRequestDto request);

	PatientSubscription updateSubscription(Long id, PatientSubscriptionRequestDto request);

	PatientSubscription findSubscriptionById(Long id);

	void deleteSubscription(Long id);
}
