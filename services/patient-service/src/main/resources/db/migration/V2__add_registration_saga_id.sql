-- Records which registration Saga created a patient profile.
-- The unique index prevents duplicate profiles when a request is retried.
ALTER TABLE patient ADD COLUMN registration_saga_id VARCHAR(36) NULL;
CREATE UNIQUE INDEX uk_patient_registration_saga_id ON patient (registration_saga_id);
