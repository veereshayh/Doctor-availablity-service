ALTER TABLE docter_availability
    ADD COLUMN IF NOT EXISTS patient_message VARCHAR(500) NULL;
