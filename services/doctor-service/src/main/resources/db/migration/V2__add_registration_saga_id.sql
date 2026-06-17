-- Records which registration Saga created a doctor profile.
-- The unique index makes repeated create calls idempotent at database level.
ALTER TABLE doctor ADD COLUMN registration_saga_id VARCHAR(36) NULL;
CREATE UNIQUE INDEX uk_doctor_registration_saga_id ON doctor (registration_saga_id);
