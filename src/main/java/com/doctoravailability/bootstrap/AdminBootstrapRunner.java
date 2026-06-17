package com.doctoravailability.bootstrap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.doctoravailability.model.AuthUser;
import com.doctoravailability.model.UserRole;
import com.doctoravailability.repo.AuthUserRepository;

/**
 * One-time admin bootstrap for fresh deployments.
 *
 * Enabled only when `app.admin.bootstrap.enabled=true` (typically via env var
 * ADMIN_BOOTSTRAP_ENABLED=true) so it can be turned off after the first start.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
@ConditionalOnProperty(prefix = "app.admin.bootstrap", name = "enabled", havingValue = "true")
public class AdminBootstrapRunner implements CommandLineRunner {

	@Value("${app.admin.bootstrap.username:}")
	private String adminUsername;

	@Value("${app.admin.bootstrap.password:}")
	private String adminPassword;

	@Autowired
	private AuthUserRepository authUserRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Override
	public void run(String... args) {
		// If an ADMIN already exists, do nothing (safe for restarts).
		if (authUserRepository.existsByRole(UserRole.ADMIN)) {
			return;
		}

		if (adminUsername == null || adminUsername.isBlank() || adminPassword == null || adminPassword.isBlank()) {
			throw new IllegalStateException(
					"Admin bootstrap enabled but username/password not provided. Set ADMIN_BOOTSTRAP_USERNAME and ADMIN_BOOTSTRAP_PASSWORD.");
		}

		if (authUserRepository.existsByUsername(adminUsername)) {
			throw new IllegalStateException(
					"Admin bootstrap enabled but username already exists: " + adminUsername);
		}

		AuthUser admin = new AuthUser();
		admin.setUsername(adminUsername.trim());
		admin.setPassword(passwordEncoder.encode(adminPassword));
		admin.setRole(UserRole.ADMIN);
		admin.setEnabled(true);
		// Admin is not linked to doctor/patient records.
		admin.setDoctorId(null);
		admin.setPatientId(null);

		authUserRepository.save(admin);
	}
}
