package com.doctoravailability.auth.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.doctoravailability.auth.client.DoctorServiceClient;
import com.doctoravailability.auth.client.PatientServiceClient;
import com.doctoravailability.auth.dto.AuthRegisterRequest;
import com.doctoravailability.auth.model.AuthUser;
import com.doctoravailability.auth.model.RegistrationSaga;
import com.doctoravailability.auth.model.RegistrationSagaStatus;
import com.doctoravailability.auth.model.UserRole;
import com.doctoravailability.auth.repo.AuthUserRepository;
import com.doctoravailability.auth.repo.RefreshTokenRepository;
import com.doctoravailability.auth.repo.RegistrationSagaRepository;

/**
 * Orchestrates doctor and patient registration across auth-service and the
 * appropriate profile service.
 *
 * <p>This class implements an orchestration-based Saga. It records every
 * completed distributed step, performs compensating deletes in reverse order
 * when a later step fails, and periodically retries compensation that could
 * not complete because a service was unavailable.</p>
 */
@Service
public class RegistrationSagaOrchestrator {

	private static final Logger log = LoggerFactory.getLogger(RegistrationSagaOrchestrator.class);

	/** Stores durable Saga progress and retry state. */
	private final RegistrationSagaRepository sagaRepository;
	/** Stores and removes the local authentication participant. */
	private final AuthUserRepository authUserRepository;
	/** Removes any session created before a late registration failure. */
	private final RefreshTokenRepository refreshTokenRepository;
	/** Creates and compensates doctor profiles through Eureka-backed Feign. */
	private final DoctorServiceClient doctorServiceClient;
	/** Creates and compensates patient profiles through Eureka-backed Feign. */
	private final PatientServiceClient patientServiceClient;
	/** Shared credential required by internal compensation endpoints. */
	private final String internalServiceToken;

	public RegistrationSagaOrchestrator(RegistrationSagaRepository sagaRepository,
			AuthUserRepository authUserRepository, RefreshTokenRepository refreshTokenRepository,
			DoctorServiceClient doctorServiceClient, PatientServiceClient patientServiceClient,
			@Value("${app.internal-service-token}") String internalServiceToken) {
		this.sagaRepository = sagaRepository;
		this.authUserRepository = authUserRepository;
		this.refreshTokenRepository = refreshTokenRepository;
		this.doctorServiceClient = doctorServiceClient;
		this.patientServiceClient = patientServiceClient;
		this.internalServiceToken = internalServiceToken;
	}

	/**
	 * Executes the forward registration steps up to persisted credentials.
	 *
	 * <p>The remote profile is created first and tagged with the Saga ID. The
	 * auth user is then saved with the returned profile ID. Any exception starts
	 * compensation before it is rethrown to the caller.</p>
	 *
	 * @param request registration data used to create the remote profile
	 * @param authUser prepared local authentication user
	 * @param role participant type, either doctor or patient
	 * @return Saga ID and persisted auth user needed to create the session
	 */
	public RegistrationSagaExecution start(AuthRegisterRequest request, AuthUser authUser, UserRole role) {
		RegistrationSaga saga = new RegistrationSaga();
		saga.setId(UUID.randomUUID().toString());
		saga.setUsername(authUser.getUsername());
		saga.setRole(role);
		saga.setStatus(RegistrationSagaStatus.STARTED);
		saga.setCreatedAt(LocalDateTime.now());
		touchAndSave(saga);

		try {
			linkProfile(request, authUser, saga);
			AuthUser savedUser = authUserRepository.saveAndFlush(authUser);
			saga.setAuthUserId(savedUser.getId());
			saga.setStatus(RegistrationSagaStatus.AUTH_CREATED);
			touchAndSave(saga);
			return new RegistrationSagaExecution(saga.getId(), savedUser);
		} catch (RuntimeException exception) {
			compensate(saga, exception);
			throw exception;
		}
	}

	/**
	 * Marks a Saga complete after credentials and the initial login session are
	 * successfully created.
	 */
	public void complete(String sagaId) {
		sagaRepository.findById(sagaId).ifPresent(saga -> {
			saga.setStatus(RegistrationSagaStatus.COMPLETED);
			saga.setFailureReason(null);
			touchAndSave(saga);
		});
	}

	/**
	 * Starts rollback for a known Saga after a late failure such as refresh-token
	 * persistence failing.
	 */
	public void compensate(String sagaId, Throwable cause) {
		sagaRepository.findById(sagaId).ifPresent(saga -> compensate(saga, cause));
	}

	/**
	 * Retries a bounded batch of compensation calls that previously failed.
	 *
	 * <p>The scheduler is intentionally idempotent: local deletes tolerate
	 * missing rows and remote participants delete only profiles owned by the
	 * supplied Saga ID.</p>
	 */
	@Scheduled(fixedDelayString = "${app.registration-saga.compensation-retry-ms:30000}")
	public void retryFailedCompensations() {
		sagaRepository.findTop20ByStatusOrderByUpdatedAtAsc(RegistrationSagaStatus.COMPENSATION_FAILED)
				.forEach(saga -> compensate(saga, new IllegalStateException("Retrying failed registration compensation")));
	}

	/**
	 * Creates or links the role-specific profile and records ownership.
	 *
	 * <p>If the request already contains a profile ID, the Saga only links it
	 * and sets {@code profileCreatedBySaga} to false. That safety flag prevents
	 * compensation from deleting pre-existing business data.</p>
	 */
	private void linkProfile(AuthRegisterRequest request, AuthUser authUser, RegistrationSaga saga) {
		if (saga.getRole() == UserRole.DOCTOR) {
			boolean createdBySaga = request.getDoctorId() == null;
			Long doctorId = createdBySaga
					? doctorServiceClient.createDoctorProfile(request, saga.getId(), internalServiceToken)
					: request.getDoctorId();
			authUser.setDoctorId(doctorId);
			saga.setProfileId(doctorId);
			saga.setProfileCreatedBySaga(createdBySaga);
		} else {
			boolean createdBySaga = request.getPatientId() == null;
			Long patientId = createdBySaga
					? patientServiceClient.createPatientProfile(request, saga.getId(), internalServiceToken)
					: request.getPatientId();
			authUser.setPatientId(patientId);
			saga.setProfileId(patientId);
			saga.setProfileCreatedBySaga(createdBySaga);
		}
		saga.setStatus(RegistrationSagaStatus.PROFILE_CREATED);
		touchAndSave(saga);
	}

	/**
	 * Runs compensating actions in reverse order of the forward flow.
	 *
	 * <p>Sessions and the auth user are removed locally, then the remote profile
	 * is deleted only when this Saga created it. A failed remote call leaves a
	 * durable {@code COMPENSATION_FAILED} record for the scheduler.</p>
	 */
	private void compensate(RegistrationSaga saga, Throwable cause) {
		if (saga.getStatus() == RegistrationSagaStatus.COMPLETED
				|| saga.getStatus() == RegistrationSagaStatus.COMPENSATED) {
			return;
		}

		saga.setStatus(RegistrationSagaStatus.COMPENSATING);
		saga.setFailureReason(messageOf(cause));
		try {
			touchAndSave(saga);
		} catch (RuntimeException statusWriteFailure) {
			log.warn("Could not persist intermediate compensation state sagaId={}", saga.getId(), statusWriteFailure);
		}

		try {
			refreshTokenRepository.findByUsernameAndRevokedFalseOrderByCreatedAtDesc(saga.getUsername())
					.forEach(refreshTokenRepository::delete);
			if (saga.getAuthUserId() != null) {
				authUserRepository.findById(saga.getAuthUserId()).ifPresent(authUserRepository::delete);
			}
			if (saga.isProfileCreatedBySaga() && saga.getProfileId() != null) {
				if (saga.getRole() == UserRole.DOCTOR) {
					doctorServiceClient.compensateDoctorProfile(saga.getId(), saga.getProfileId(), internalServiceToken);
				} else {
					patientServiceClient.compensatePatientProfile(saga.getId(), saga.getProfileId(), internalServiceToken);
				}
			}
			saga.setStatus(RegistrationSagaStatus.COMPENSATED);
			touchAndSave(saga);
			log.info("Registration saga compensated sagaId={} username={}", saga.getId(), saga.getUsername());
		} catch (RuntimeException compensationFailure) {
			saga.setStatus(RegistrationSagaStatus.COMPENSATION_FAILED);
			saga.setFailureReason(messageOf(compensationFailure));
			touchAndSave(saga);
			log.error("Registration saga compensation failed sagaId={} username={}", saga.getId(), saga.getUsername(),
					compensationFailure);
		}
	}

	/** Updates the transition timestamp and persists the latest Saga state. */
	private void touchAndSave(RegistrationSaga saga) {
		saga.setUpdatedAt(LocalDateTime.now());
		sagaRepository.save(saga);
	}

	/** Produces a bounded, human-readable failure description for the database. */
	private String messageOf(Throwable throwable) {
		String message = throwable == null ? null : throwable.getMessage();
		if (message == null || message.isBlank()) {
			message = throwable == null ? "Unknown registration failure" : throwable.getClass().getSimpleName();
		}
		return message.length() > 1000 ? message.substring(0, 1000) : message;
	}
}
