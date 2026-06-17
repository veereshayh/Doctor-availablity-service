-- Initial core schema for a fresh database.
-- Safe to run on an empty DB; existing environments can use flyway baseline-on-migrate.

CREATE TABLE IF NOT EXISTS hospital (
  id BIGINT NOT NULL AUTO_INCREMENT,
  hospital_name VARCHAR(100) NOT NULL,
  address VARCHAR(255) NOT NULL,
  city VARCHAR(100) NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS docter (
  docter_id BIGINT NOT NULL AUTO_INCREMENT,
  docter_name VARCHAR(100) NOT NULL,
  specilazation VARCHAR(100) NOT NULL,
  hospital_name VARCHAR(100) NOT NULL,
  city VARCHAR(100) NOT NULL,
  hospital_id BIGINT NULL,
  PRIMARY KEY (docter_id),
  CONSTRAINT fk_docter_hospital_id FOREIGN KEY (hospital_id) REFERENCES hospital (id)
);

CREATE TABLE IF NOT EXISTS patient (
  id BIGINT NOT NULL AUTO_INCREMENT,
  patient_name VARCHAR(100) NOT NULL,
  mobile_number VARCHAR(10) NOT NULL,
  email VARCHAR(254) NOT NULL,
  city VARCHAR(100) NOT NULL,
  preferred_notification_type VARCHAR(20) NOT NULL,
  notification_enabled BOOLEAN NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS auth_user (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL,
  docter_id BIGINT NULL,
  patient_id BIGINT NULL,
  enabled BOOLEAN NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_auth_user_username (username),
  CONSTRAINT fk_auth_user_docter_id FOREIGN KEY (docter_id) REFERENCES docter (docter_id),
  CONSTRAINT fk_auth_user_patient_id FOREIGN KEY (patient_id) REFERENCES patient (id)
);

CREATE TABLE IF NOT EXISTS docter_availability (
  id BIGINT NOT NULL AUTO_INCREMENT,
  docter_id BIGINT NOT NULL,
  docter_name VARCHAR(100) NOT NULL,
  specilazation VARCHAR(100) NOT NULL,
  hospital_name VARCHAR(100) NOT NULL,
  available_date DATE NOT NULL,
  start_time TIME NOT NULL,
  end_time TIME NOT NULL,
  availability_status VARCHAR(20) NOT NULL,
  last_updated_time DATETIME NULL,
  updated_by VARCHAR(100) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_docter_availability_docter_id FOREIGN KEY (docter_id) REFERENCES docter (docter_id)
);

CREATE TABLE IF NOT EXISTS patient_subscription (
  id BIGINT NOT NULL AUTO_INCREMENT,
  patient_id BIGINT NOT NULL,
  docter_id BIGINT NULL,
  hospital_name VARCHAR(100) NULL,
  specilazation VARCHAR(100) NOT NULL,
  city VARCHAR(100) NOT NULL,
  required_date DATE NOT NULL,
  active BOOLEAN NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_patient_subscription_patient_id FOREIGN KEY (patient_id) REFERENCES patient (id),
  CONSTRAINT fk_patient_subscription_docter_id FOREIGN KEY (docter_id) REFERENCES docter (docter_id)
);

CREATE TABLE IF NOT EXISTS notification_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  patient_id BIGINT NOT NULL,
  patient_name VARCHAR(100) NULL,
  notification_type VARCHAR(20) NULL,
  notification_status VARCHAR(20) NULL,
  recipient_address VARCHAR(255) NULL,
  message TEXT NULL,
  docter_id BIGINT NULL,
  hospital_name VARCHAR(100) NULL,
  specilazation VARCHAR(100) NULL,
  city VARCHAR(100) NULL,
  available_date DATE NULL,
  sent_at DATETIME NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_notification_log_patient_id FOREIGN KEY (patient_id) REFERENCES patient (id),
  CONSTRAINT fk_notification_log_docter_id FOREIGN KEY (docter_id) REFERENCES docter (docter_id)
);

CREATE INDEX IF NOT EXISTS idx_docter_hospital_id ON docter (hospital_id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_patient_email_unique ON patient (email);
CREATE INDEX IF NOT EXISTS idx_patient_city ON patient (city);
