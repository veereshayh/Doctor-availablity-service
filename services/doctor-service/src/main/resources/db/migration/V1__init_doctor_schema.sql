CREATE TABLE IF NOT EXISTS hospital (
    id BIGINT NOT NULL AUTO_INCREMENT,
    hospital_name VARCHAR(255) NOT NULL,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
);

CREATE INDEX idx_hospital_name ON hospital (hospital_name);
CREATE INDEX idx_hospital_city ON hospital (city);

CREATE TABLE IF NOT EXISTS doctor (
    doctor_id BIGINT NOT NULL AUTO_INCREMENT,
    doctor_name VARCHAR(255) NOT NULL,
    specilazation VARCHAR(255) NOT NULL,
    hospital_name VARCHAR(255) NOT NULL,
    city VARCHAR(255) NOT NULL,
    hospital_id BIGINT NULL,
    photo_file_name VARCHAR(255) NULL,
    photo_storage_path VARCHAR(255) NULL,
    verification_status VARCHAR(255) NOT NULL,
    verification_notes VARCHAR(255) NULL,
    PRIMARY KEY (doctor_id)
);

CREATE INDEX idx_doctor_name ON doctor (doctor_name);
CREATE INDEX idx_doctor_hospital_name ON doctor (hospital_name);
CREATE INDEX idx_doctor_city_specialization ON doctor (city, specilazation);
CREATE INDEX idx_doctor_specialization ON doctor (specilazation);
CREATE INDEX idx_doctor_hospital_id ON doctor (hospital_id);
