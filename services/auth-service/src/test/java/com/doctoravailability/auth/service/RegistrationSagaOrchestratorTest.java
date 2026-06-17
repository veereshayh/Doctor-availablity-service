package com.doctoravailability.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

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
 * Verifies successful Saga orchestration and the rules that protect existing
 * doctor or patient profiles during compensation.
 */
@ExtendWith(MockitoExtension.class)
class RegistrationSagaOrchestratorTest {

	/** Test-only shared credential supplied to internal participant calls. */
	private static final String INTERNAL_TOKEN = "test-internal-token";

	@Mock
	private RegistrationSagaRepository sagaRepository;

	@Mock
	private AuthUserRepository authUserRepository;

	@Mock
	private RefreshTokenRepository refreshTokenRepository;

	@Mock
	private DoctorServiceClient doctorServiceClient;

	@Mock
	private PatientServiceClient patientServiceClient;

	private RegistrationSagaOrchestrator orchestrator;

	/** Builds the orchestrator with mocked databases and remote participants. */
	@BeforeEach
	void setUp() {
		orchestrator = new RegistrationSagaOrchestrator(sagaRepository, authUserRepository, refreshTokenRepository,
				doctorServiceClient, patientServiceClient, INTERNAL_TOKEN);
		when(sagaRepository.save(any(RegistrationSaga.class))).thenAnswer(invocation -> invocation.getArgument(0));
	}

	/** Confirms the normal doctor registration path links both persisted records. */
	@Test
	void createsDoctorProfileAndAuthUserAsOneSaga() {
		AuthRegisterRequest request = doctorRequest();
		AuthUser authUser = authUser("doctor-one", UserRole.DOCTOR);
		when(doctorServiceClient.createDoctorProfile(eq(request), anyString(), eq(INTERNAL_TOKEN))).thenReturn(41L);
		when(authUserRepository.saveAndFlush(authUser)).thenAnswer(invocation -> {
			authUser.setId(9L);
			return authUser;
		});

		RegistrationSagaExecution execution = orchestrator.start(request, authUser, UserRole.DOCTOR);

		assertThat(execution.authUser().getDoctorId()).isEqualTo(41L);
		assertThat(execution.authUser().getId()).isEqualTo(9L);
		verify(doctorServiceClient, never()).compensateDoctorProfile(anyString(), any(), anyString());
	}

	/**
	 * Simulates a local auth database failure after remote profile creation and
	 * verifies that the compensating doctor delete is issued.
	 */
	@Test
	void compensatesDoctorProfileWhenAuthUserCreationFails() {
		AuthRegisterRequest request = doctorRequest();
		AuthUser authUser = authUser("duplicate-doctor", UserRole.DOCTOR);
		when(doctorServiceClient.createDoctorProfile(eq(request), anyString(), eq(INTERNAL_TOKEN))).thenReturn(77L);
		when(authUserRepository.saveAndFlush(authUser))
				.thenThrow(new DataIntegrityViolationException("duplicate username"));
		when(refreshTokenRepository.findByUsernameAndRevokedFalseOrderByCreatedAtDesc("duplicate-doctor"))
				.thenReturn(List.of());

		assertThatThrownBy(() -> orchestrator.start(request, authUser, UserRole.DOCTOR))
				.isInstanceOf(DataIntegrityViolationException.class);

		verify(doctorServiceClient).compensateDoctorProfile(anyString(), eq(77L), eq(INTERNAL_TOKEN));
		verify(sagaRepository, atLeastOnce()).save(org.mockito.ArgumentMatchers.argThat(
				saga -> saga.getStatus() == RegistrationSagaStatus.COMPENSATED));
	}

	/**
	 * Ensures compensation never deletes a patient profile that existed before
	 * the Saga and was merely referenced by ID.
	 */
	@Test
	void doesNotDeleteAnExistingPatientProfileDuringCompensation() {
		AuthRegisterRequest request = new AuthRegisterRequest();
		request.setPatientId(55L);
		AuthUser authUser = authUser("linked-patient", UserRole.PATIENT);
		when(authUserRepository.saveAndFlush(authUser))
				.thenThrow(new DataIntegrityViolationException("auth write failed"));
		when(refreshTokenRepository.findByUsernameAndRevokedFalseOrderByCreatedAtDesc("linked-patient"))
				.thenReturn(List.of());

		assertThatThrownBy(() -> orchestrator.start(request, authUser, UserRole.PATIENT))
				.isInstanceOf(DataIntegrityViolationException.class);

		verify(patientServiceClient, never()).compensatePatientProfile(anyString(), any(), anyString());
	}

	/** Creates the minimum doctor profile data required by the Saga test. */
	private AuthRegisterRequest doctorRequest() {
		AuthRegisterRequest request = new AuthRegisterRequest();
		request.setDoctorName("Doctor One");
		request.setSpecilazation("Cardiology");
		request.setHospitalId(1L);
		return request;
	}

	/** Creates an unsaved auth user participant for a requested role. */
	private AuthUser authUser(String username, UserRole role) {
		AuthUser authUser = new AuthUser();
		authUser.setUsername(username);
		authUser.setRole(role);
		authUser.setEnabled(true);
		return authUser;
	}
}
