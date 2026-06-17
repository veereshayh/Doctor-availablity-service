CREATE TABLE IF NOT EXISTS patient (
    id BIGINT NOT NULL AUTO_INCREMENT,
    patient_name VARCHAR(255) NOT NULL,
    mobile_number VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    city VARCHAR(255) NOT NULL,
    preferred_notification_type VARCHAR(255) NOT NULL,
    notification_enabled BOOLEAN NOT NULL,
    PRIMARY KEY (id)
);

CREATE INDEX idx_patient_city ON patient (city);
CREATE INDEX idx_patient_mobile_number ON patient (mobile_number);
CREATE INDEX idx_patient_email ON patient (email);
