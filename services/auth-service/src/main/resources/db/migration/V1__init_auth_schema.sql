CREATE TABLE IF NOT EXISTS auth_user (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    doctor_id BIGINT NULL,
    patient_id BIGINT NULL,
    enabled BOOLEAN NOT NULL,
    doctor_verified BOOLEAN NOT NULL,
    doctor_verification_status VARCHAR(20) NULL,
    doctor_certificate_file_name VARCHAR(255) NULL,
    doctor_certificate_storage_path VARCHAR(255) NULL,
    doctor_verification_notes VARCHAR(255) NULL,
    doctor_verified_at DATETIME NULL,
    doctor_verified_by VARCHAR(255) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_auth_user_username UNIQUE (username)
);

CREATE INDEX idx_auth_user_role ON auth_user (role);
CREATE INDEX idx_auth_user_doctor_verification ON auth_user (role, doctor_verification_status);
CREATE INDEX idx_auth_user_doctor_id ON auth_user (doctor_id);
CREATE INDEX idx_auth_user_patient_id ON auth_user (patient_id);

CREATE TABLE IF NOT EXISTS refresh_token (
    id BIGINT NOT NULL AUTO_INCREMENT,
    token VARCHAR(2048) NOT NULL,
    username VARCHAR(255) NOT NULL,
    expires_at DATETIME NOT NULL,
    revoked BOOLEAN NOT NULL,
    created_at DATETIME NOT NULL,
    last_used_at DATETIME NOT NULL,
    ip_address VARCHAR(64) NULL,
    user_agent VARCHAR(512) NULL,
    revoked_at DATETIME NULL,
    PRIMARY KEY (id)
);

CREATE INDEX idx_refresh_token_username_revoked_created ON refresh_token (username, revoked, created_at);
CREATE INDEX idx_refresh_token_expires_at ON refresh_token (expires_at);
