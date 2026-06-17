CREATE TABLE IF NOT EXISTS doctor_weekly_schedule (
  id BIGINT NOT NULL AUTO_INCREMENT,
  doctor_id BIGINT NOT NULL,
  day_of_week VARCHAR(20) NOT NULL,
  start_time TIME NOT NULL,
  end_time TIME NOT NULL,
  active BOOLEAN NOT NULL,
  patient_message VARCHAR(500) NULL,
  updated_at DATETIME NULL,
  updated_by VARCHAR(100) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_doctor_weekly_schedule_doctor_id FOREIGN KEY (doctor_id) REFERENCES doctor (doctor_id),
  CONSTRAINT uk_doctor_weekly_schedule_doctor_day UNIQUE (doctor_id, day_of_week)
);

CREATE INDEX idx_doctor_weekly_schedule_doctor_day ON doctor_weekly_schedule (doctor_id, day_of_week);
