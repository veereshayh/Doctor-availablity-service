CREATE TABLE patient_subscription (
    id BIGINT NOT NULL AUTO_INCREMENT,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NULL,
    doctor_name VARCHAR(100) NULL,
    hospital_name VARCHAR(100) NULL,
    specilazation VARCHAR(100) NULL,
    city VARCHAR(100) NULL,
    required_date DATE NULL,
    active BIT NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    INDEX idx_subscription_patient (patient_id),
    INDEX idx_subscription_doctor (doctor_id),
    INDEX idx_subscription_active_date (active, required_date)
);

CREATE TABLE notification_log (
    id BIGINT NOT NULL AUTO_INCREMENT,
    patient_id BIGINT NOT NULL,
    patient_name VARCHAR(100) NULL,
    notification_type VARCHAR(40) NOT NULL,
    notification_status VARCHAR(40) NOT NULL,
    recipient_address VARCHAR(255) NULL,
    message VARCHAR(2000) NOT NULL,
    doctor_id BIGINT NULL,
    doctor_name VARCHAR(100) NULL,
    hospital_name VARCHAR(100) NULL,
    specilazation VARCHAR(100) NULL,
    city VARCHAR(100) NULL,
    available_date DATE NULL,
    sent_at DATETIME(6) NOT NULL,
    read_at DATETIME(6) NULL,
    PRIMARY KEY (id),
    INDEX idx_notification_patient_sent (patient_id, sent_at),
    INDEX idx_notification_patient_unread (patient_id, read_at),
    INDEX idx_notification_doctor_date (doctor_id, available_date)
);
