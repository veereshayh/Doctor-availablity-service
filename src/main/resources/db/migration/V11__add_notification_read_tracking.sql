ALTER TABLE notification_log
  ADD COLUMN read_at DATETIME NULL;

CREATE INDEX idx_notification_log_patient_read_at ON notification_log (patient_id, read_at);
