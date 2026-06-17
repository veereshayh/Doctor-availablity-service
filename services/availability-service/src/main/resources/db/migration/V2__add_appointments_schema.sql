CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    patient_id BIGINT NOT NULL,
    patient_name VARCHAR(100) NULL,
    doctor_id BIGINT NOT NULL,
    appointment_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    appointment_status VARCHAR(50) NOT NULL,
    patient_message VARCHAR(255) NULL,
    created_at DATETIME NOT NULL,
    version BIGINT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_appointment_doctor_slot UNIQUE (doctor_id, appointment_date, start_time, end_time)
);

CREATE INDEX idx_appointments_patient ON appointments (patient_id, appointment_date);
CREATE INDEX idx_appointments_doctor_date ON appointments (doctor_id, appointment_date);
