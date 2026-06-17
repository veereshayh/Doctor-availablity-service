package com.doctoravailability.bootstrap;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Compatibility fixer for environments created before ADMIN role existed.
 *
 * If an old database created `auth_user.role` as a MySQL ENUM without ADMIN,
 * inserting ADMIN can fail with: "Data truncated for column 'role'".
 *
 * This runner executes before admin bootstrap and ensures the column is wide
 * enough (VARCHAR(20)).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@ConditionalOnProperty(prefix = "app.admin.bootstrap", name = "enabled", havingValue = "true")
public class AuthUserRoleColumnFixerRunner implements CommandLineRunner {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Override
	public void run(String... args) {
		// Detect current column type via INFORMATION_SCHEMA.
		// Works on MySQL/MariaDB.
		Map<String, Object> row = jdbcTemplate.queryForMap("""
				SELECT DATA_TYPE, COLUMN_TYPE, CHARACTER_MAXIMUM_LENGTH
				FROM INFORMATION_SCHEMA.COLUMNS
				WHERE TABLE_SCHEMA = DATABASE()
				  AND TABLE_NAME = 'auth_user'
				  AND COLUMN_NAME = 'role'
				""");

		String dataType = row.get("DATA_TYPE") != null ? row.get("DATA_TYPE").toString() : null;
		String columnType = row.get("COLUMN_TYPE") != null ? row.get("COLUMN_TYPE").toString() : null;
		Integer maxLen = null;
		Object lenObj = row.get("CHARACTER_MAXIMUM_LENGTH");
		if (lenObj instanceof Number num) {
			maxLen = num.intValue();
		}

		boolean needsFix = false;
		if (dataType != null && dataType.equalsIgnoreCase("enum")) {
			needsFix = true;
		}
		// If it's a VARCHAR but too small, also fix.
		if (!needsFix && maxLen != null && maxLen < 20) {
			needsFix = true;
		}

		if (!needsFix) {
			return;
		}

		jdbcTemplate.execute("ALTER TABLE auth_user MODIFY COLUMN role VARCHAR(20) NOT NULL");
	}
}

