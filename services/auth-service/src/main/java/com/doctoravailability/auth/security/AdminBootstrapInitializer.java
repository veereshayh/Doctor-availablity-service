package com.doctoravailability.auth.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.doctoravailability.auth.model.DoctorVerificationStatus;
import com.doctoravailability.auth.model.AuthUser;
import com.doctoravailability.auth.model.UserRole;
import com.doctoravailability.auth.repo.AuthUserRepository;

@Component
public class AdminBootstrapInitializer implements ApplicationRunner {

	private final AuthUserRepository authUserRepository;
	private final PasswordEncoder passwordEncoder;

	@Value("${app.admin.bootstrap.enabled:false}")
	private boolean bootstrapEnabled;

	@Value("${app.admin.bootstrap.username:}")
	private String bootstrapUsername;

	@Value("${app.admin.bootstrap.password:}")
	private String bootstrapPassword;

	public AdminBootstrapInitializer(AuthUserRepository authUserRepository, PasswordEncoder passwordEncoder) {
		this.authUserRepository = authUserRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (!bootstrapEnabled) {
			return;
		}
		if (bootstrapUsername == null || bootstrapUsername.isBlank() || bootstrapPassword == null
				|| bootstrapPassword.isBlank()) {
			throw new IllegalStateException(
					"Admin bootstrap is enabled but username/password are missing. Set APP_ADMIN_BOOTSTRAP_USERNAME and APP_ADMIN_BOOTSTRAP_PASSWORD.");
		}
		authUserRepository.findByUsername(bootstrapUsername).orElseGet(() -> {
			AuthUser admin = new AuthUser();
			admin.setUsername(bootstrapUsername);
			admin.setPassword(passwordEncoder.encode(bootstrapPassword));
			admin.setRole(UserRole.ADMIN);
			admin.setEnabled(true);
			admin.setDoctorVerified(true);
			admin.setDoctorVerificationStatus(DoctorVerificationStatus.APPROVED);
			return authUserRepository.save(admin);
		});
	}
}
