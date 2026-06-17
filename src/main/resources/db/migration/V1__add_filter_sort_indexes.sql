-- Filter/sort indexes for doctor availability service.
-- Designed to be safe on existing databases.

CREATE INDEX IF NOT EXISTS idx_docter_availability_docter_date_status
    ON docter_availability (docter_id, available_date, availability_status);

CREATE INDEX IF NOT EXISTS idx_docter_availability_docter_date
    ON docter_availability (docter_id, available_date);

CREATE INDEX IF NOT EXISTS idx_docter_availability_docter_status
    ON docter_availability (docter_id, availability_status);

CREATE INDEX IF NOT EXISTS idx_patient_subscription_patient_date_active
    ON patient_subscription (patient_id, required_date, active);

CREATE INDEX IF NOT EXISTS idx_patient_subscription_patient_active
    ON patient_subscription (patient_id, active);

CREATE INDEX IF NOT EXISTS idx_patient_subscription_patient_date
    ON patient_subscription (patient_id, required_date);

CREATE INDEX IF NOT EXISTS idx_docter_city_spec_hospital
    ON docter (city, specilazation, hospital_name);

CREATE INDEX IF NOT EXISTS idx_notification_log_patient_sent_at
    ON notification_log (patient_id, sent_at);

CREATE INDEX IF NOT EXISTS idx_notification_log_patient_type
    ON notification_log (patient_id, notification_type);

CREATE INDEX IF NOT EXISTS idx_notification_log_patient_status
    ON notification_log (patient_id, notification_status);
