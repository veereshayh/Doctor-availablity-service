ALTER TABLE auth_user
  ADD COLUMN doctor_verified BOOLEAN NOT NULL DEFAULT TRUE,
  ADD COLUMN doctor_verification_status VARCHAR(20) NULL,
  ADD COLUMN doctor_certificate_file_name VARCHAR(255) NULL,
  ADD COLUMN doctor_certificate_storage_path VARCHAR(500) NULL,
  ADD COLUMN doctor_verification_notes VARCHAR(500) NULL,
  ADD COLUMN doctor_verified_at DATETIME NULL,
  ADD COLUMN doctor_verified_by VARCHAR(100) NULL;

UPDATE auth_user
SET doctor_verified = CASE WHEN role = 'DOCTOR' THEN TRUE ELSE TRUE END,
    doctor_verification_status = CASE WHEN role = 'DOCTOR' THEN 'APPROVED' ELSE 'APPROVED' END
WHERE doctor_verification_status IS NULL;
