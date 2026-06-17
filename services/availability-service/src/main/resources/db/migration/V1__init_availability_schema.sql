CREATE TABLE IF NOT EXISTS doctor_availability (
    id BIGINT NOT NULL AUTO_INCREMENT,
    doctor_id BIGINT NOT NULL,
    doctor_name VARCHAR(255) NOT NULL,
    specilazation VARCHAR(255) NOT NULL,
    hospital_name VARCHAR(255) NOT NULL,
    available_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    availability_status VARCHAR(255) NOT NULL,
    patient_message VARCHAR(255) NULL,
    last_updated_time DATETIME NULL,
    updated_by VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
);

CREATE INDEX idx_doctor_availability_doctor_date ON doctor_availability (doctor_id, available_date);
CREATE INDEX idx_doctor_availability_search ON doctor_availability (hospital_name, specilazation, available_date);
CREATE INDEX idx_doctor_availability_status ON doctor_availability (availability_status);

CREATE TABLE IF NOT EXISTS doctor_weekly_schedule (
    id BIGINT NOT NULL AUTO_INCREMENT,
    doctor_id BIGINT NULL,
    day_of_week VARCHAR(255) NULL,
    start_time TIME NULL,
    end_time TIME NULL,
    active BOOLEAN NOT NULL,
    patient_message VARCHAR(255) NULL,
    updated_at DATETIME NULL,
    updated_by VARCHAR(255) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_doctor_weekly_schedule_doctor_day UNIQUE (doctor_id, day_of_week)
);

CREATE INDEX idx_doctor_weekly_schedule_doctor ON doctor_weekly_schedule (doctor_id);
