package com.doctoravailability.notification.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.notification.dto.PatientSubscriptionRequestDto;
import com.doctoravailability.notification.model.PatientSubscription;
import com.doctoravailability.notification.repo.PatientSubscriptionRepository;

@Service
public class PatientSubscriptionServiceImpl implements PatientSubscriptionService {

	private final PatientSubscriptionRepository patientSubscriptionRepository;

	public PatientSubscriptionServiceImpl(PatientSubscriptionRepository patientSubscriptionRepository) {
		this.patientSubscriptionRepository = patientSubscriptionRepository;
	}

	@Override
	public Page<PatientSubscription> findSubscriptions(Long patientId, Boolean active, LocalDate requiredDate,
			Long doctorId, String doctorName, String hospitalName, String specilazation, String city, Pageable pageable) {
		if (patientId == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "patientId is required");
		}
		return patientSubscriptionRepository.findByPatientAndSearchFilters(patientId, active, requiredDate, doctorId,
				normalize(doctorName), normalize(hospitalName), normalize(specilazation), normalize(city), pageable);
	}

	@Override
	public PatientSubscription addSubscription(PatientSubscriptionRequestDto request) {
		PatientSubscription subscription = new PatientSubscription();
		apply(subscription, request);
		return patientSubscriptionRepository.save(subscription);
	}

	@Override
	public PatientSubscription updateSubscription(Long id, PatientSubscriptionRequestDto request) {
		PatientSubscription subscription = findSubscriptionById(id);
		apply(subscription, request);
		return patientSubscriptionRepository.save(subscription);
	}

	@Override
	public PatientSubscription findSubscriptionById(Long id) {
		return patientSubscriptionRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Subscription not found with id: " + id));
	}

	@Override
	public void deleteSubscription(Long id) {
		PatientSubscription subscription = findSubscriptionById(id);
		patientSubscriptionRepository.delete(subscription);
	}

	private void apply(PatientSubscription subscription, PatientSubscriptionRequestDto request) {
		subscription.setPatientId(request.patientId());
		subscription.setDoctorId(request.doctorId());
		subscription.setDoctorName(normalize(request.doctorName()));
		subscription.setHospitalName(normalize(request.hospitalName()));
		subscription.setSpecilazation(normalize(request.specilazation()));
		subscription.setCity(normalize(request.city()));
		subscription.setRequiredDate(request.requiredDate());
		subscription.setActive(request.active() == null || request.active());
	}

	private String normalize(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}
}
