package com.doctoravailability.bootstrap;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.doctoravailability.model.AuthUser;
import com.doctoravailability.model.UserRole;
import com.doctoravailability.repo.AuthUserRepository;
import com.doctoravailability.repo.DoctorAvailabilityRepository;
import com.doctoravailability.repo.DoctorRepository;
import com.doctoravailability.repo.HospitalRepository;
import com.doctoravailability.repo.NotificationLogRepository;
import com.doctoravailability.repo.PatientRepository;
import com.doctoravailability.repo.PatientSubscriptionRepository;
import com.doctoravailability.repo.RefreshTokenRepository;

@Component
@Profile("dev")
@Order(10)
@ConditionalOnProperty(name = "app.bootstrap.reset-demo-data", havingValue = "true")
public class DemoDataResetRunner implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(DemoDataResetRunner.class);

	private final RefreshTokenRepository refreshTokenRepository;
	private final AuthUserRepository authUserRepository;
	private final NotificationLogRepository notificationLogRepository;
	private final PatientSubscriptionRepository patientSubscriptionRepository;
	private final DoctorAvailabilityRepository doctorAvailabilityRepository;
	private final PatientRepository patientRepository;
	private final DoctorRepository doctorRepository;
	private final HospitalRepository hospitalRepository;

	public DemoDataResetRunner(RefreshTokenRepository refreshTokenRepository, AuthUserRepository authUserRepository,
			NotificationLogRepository notificationLogRepository, PatientSubscriptionRepository patientSubscriptionRepository,
			DoctorAvailabilityRepository doctorAvailabilityRepository, PatientRepository patientRepository,
			DoctorRepository doctorRepository, HospitalRepository hospitalRepository) {
		this.refreshTokenRepository = refreshTokenRepository;
		this.authUserRepository = authUserRepository;
		this.notificationLogRepository = notificationLogRepository;
		this.patientSubscriptionRepository = patientSubscriptionRepository;
		this.doctorAvailabilityRepository = doctorAvailabilityRepository;
		this.patientRepository = patientRepository;
		this.doctorRepository = doctorRepository;
		this.hospitalRepository = hospitalRepository;
	}

	@Override
	@Transactional
	public void run(String... args) {
		log.warn("Resetting local demo data because app.bootstrap.reset-demo-data=true");

		refreshTokenRepository.deleteAllInBatch();

		List<AuthUser> demoUsers = authUserRepository.findByRoleIn(List.of(UserRole.DOCTOR, UserRole.PATIENT));
		if (!demoUsers.isEmpty()) {
			authUserRepository.deleteAllInBatch(demoUsers);
		}

		notificationLogRepository.deleteAllInBatch();
		patientSubscriptionRepository.deleteAllInBatch();
		doctorAvailabilityRepository.deleteAllInBatch();
		patientRepository.deleteAllInBatch();
		doctorRepository.deleteAllInBatch();
		hospitalRepository.deleteAllInBatch();

		log.warn("Local demo data reset completed. Bootstrap data will be recreated on this startup.");
	}
}
