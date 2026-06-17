package com.doctoravailability.bootstrap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.doctoravailability.model.AuthUser;
import com.doctoravailability.model.UserRole;
import com.doctoravailability.repo.AuthUserRepository;

@Component
@ConditionalOnProperty(name = "app.admin.bootstrap.enabled", havingValue = "true")
public class AdminBootstrapLoader implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminBootstrapLoader.class);

	private final AuthUserRepository authUserRepository;
	private final PasswordEncoder passwordEncoder;

	@Value("${app.admin.bootstrap.username:}")
	private String username;

	@Value("${app.admin.bootstrap.password:}")
	private String password;

	public AdminBootstrapLoader(AuthUserRepository authUserRepository, PasswordEncoder passwordEncoder) {
		this.authUserRepository = authUserRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional
	public void run(String... args) {
		if (authUserRepository.existsByRole(UserRole.ADMIN)) {
			log.info("Admin bootstrap skipped (ADMIN already exists)");
			return;
		}

		if (username == null || username.isBlank() || password == null || password.isBlank()) {
			log.warn("Admin bootstrap enabled but username/password not provided; skipping admin creation");
			return;
		}

		if (authUserRepository.existsByUsername(username)) {
			log.warn("Admin bootstrap username already exists; skipping admin creation");
			return;
		}

		AuthUser admin = new AuthUser();
		admin.setUsername(username.trim());
		admin.setPassword(passwordEncoder.encode(password));
		admin.setRole(UserRole.ADMIN);
		admin.setEnabled(true);
		admin.setDoctorId(null);
		admin.setPatientId(null);
		authUserRepository.save(admin);

		log.info("Bootstrapped initial ADMIN user: username={}", admin.getUsername());
	}
}
