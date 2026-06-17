SET @schema_name = DATABASE();

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'auth_user'
              AND column_name = 'doctorId'
        ),
        'ALTER TABLE auth_user RENAME COLUMN doctorId TO doctor_id',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'auth_user'
              AND column_name = 'patientId'
        ),
        'ALTER TABLE auth_user RENAME COLUMN patientId TO patient_id',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'doctor'
              AND column_name = 'doctorName'
        ),
        'ALTER TABLE doctor RENAME COLUMN doctorName TO doctor_name',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'doctor'
              AND column_name = 'hospitalName'
        ),
        'ALTER TABLE doctor RENAME COLUMN hospitalName TO hospital_name',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'doctor'
              AND column_name = 'hospitalId'
        ),
        'ALTER TABLE doctor RENAME COLUMN hospitalId TO hospital_id',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'doctor_availability'
              AND column_name = 'doctorId'
        ),
        'ALTER TABLE doctor_availability RENAME COLUMN doctorId TO doctor_id',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'doctor_availability'
              AND column_name = 'doctorName'
        ),
        'ALTER TABLE doctor_availability RENAME COLUMN doctorName TO doctor_name',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'doctor_availability'
              AND column_name = 'hospitalName'
        ),
        'ALTER TABLE doctor_availability RENAME COLUMN hospitalName TO hospital_name',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'doctor_availability'
              AND column_name = 'availableDate'
        ),
        'ALTER TABLE doctor_availability RENAME COLUMN availableDate TO available_date',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'doctor_availability'
              AND column_name = 'startTime'
        ),
        'ALTER TABLE doctor_availability RENAME COLUMN startTime TO start_time',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'doctor_availability'
              AND column_name = 'endTime'
        ),
        'ALTER TABLE doctor_availability RENAME COLUMN endTime TO end_time',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'doctor_availability'
              AND column_name = 'availabilityStatus'
        ),
        'ALTER TABLE doctor_availability RENAME COLUMN availabilityStatus TO availability_status',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'doctor_availability'
              AND column_name = 'patientMessage'
        ),
        'ALTER TABLE doctor_availability RENAME COLUMN patientMessage TO patient_message',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'doctor_availability'
              AND column_name = 'lastUpdatedTime'
        ),
        'ALTER TABLE doctor_availability RENAME COLUMN lastUpdatedTime TO last_updated_time',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'doctor_availability'
              AND column_name = 'updatedBy'
        ),
        'ALTER TABLE doctor_availability RENAME COLUMN updatedBy TO updated_by',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'patient'
              AND column_name = 'patientName'
        ),
        'ALTER TABLE patient RENAME COLUMN patientName TO patient_name',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'patient'
              AND column_name = 'mobileNumber'
        ),
        'ALTER TABLE patient RENAME COLUMN mobileNumber TO mobile_number',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'patient'
              AND column_name = 'preferredNotificationType'
        ),
        'ALTER TABLE patient RENAME COLUMN preferredNotificationType TO preferred_notification_type',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'patient'
              AND column_name = 'notificationEnabled'
        ),
        'ALTER TABLE patient RENAME COLUMN notificationEnabled TO notification_enabled',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'patient_subscription'
              AND column_name = 'patientId'
        ),
        'ALTER TABLE patient_subscription RENAME COLUMN patientId TO patient_id',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'patient_subscription'
              AND column_name = 'doctorId'
        ),
        'ALTER TABLE patient_subscription RENAME COLUMN doctorId TO doctor_id',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'patient_subscription'
              AND column_name = 'hospitalName'
        ),
        'ALTER TABLE patient_subscription RENAME COLUMN hospitalName TO hospital_name',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'patient_subscription'
              AND column_name = 'requiredDate'
        ),
        'ALTER TABLE patient_subscription RENAME COLUMN requiredDate TO required_date',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'notification_log'
              AND column_name = 'patientId'
        ),
        'ALTER TABLE notification_log RENAME COLUMN patientId TO patient_id',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'notification_log'
              AND column_name = 'patientName'
        ),
        'ALTER TABLE notification_log RENAME COLUMN patientName TO patient_name',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'notification_log'
              AND column_name = 'notificationType'
        ),
        'ALTER TABLE notification_log RENAME COLUMN notificationType TO notification_type',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'notification_log'
              AND column_name = 'notificationStatus'
        ),
        'ALTER TABLE notification_log RENAME COLUMN notificationStatus TO notification_status',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'notification_log'
              AND column_name = 'recipientAddress'
        ),
        'ALTER TABLE notification_log RENAME COLUMN recipientAddress TO recipient_address',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'notification_log'
              AND column_name = 'doctorId'
        ),
        'ALTER TABLE notification_log RENAME COLUMN doctorId TO doctor_id',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'notification_log'
              AND column_name = 'hospitalName'
        ),
        'ALTER TABLE notification_log RENAME COLUMN hospitalName TO hospital_name',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'notification_log'
              AND column_name = 'availableDate'
        ),
        'ALTER TABLE notification_log RENAME COLUMN availableDate TO available_date',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'notification_log'
              AND column_name = 'sentAt'
        ),
        'ALTER TABLE notification_log RENAME COLUMN sentAt TO sent_at',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'refresh_token'
              AND column_name = 'expiresAt'
        ),
        'ALTER TABLE refresh_token RENAME COLUMN expiresAt TO expires_at',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'refresh_token'
              AND column_name = 'createdAt'
        ),
        'ALTER TABLE refresh_token RENAME COLUMN createdAt TO created_at',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'refresh_token'
              AND column_name = 'lastUsedAt'
        ),
        'ALTER TABLE refresh_token RENAME COLUMN lastUsedAt TO last_used_at',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'refresh_token'
              AND column_name = 'ipAddress'
        ),
        'ALTER TABLE refresh_token RENAME COLUMN ipAddress TO ip_address',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'refresh_token'
              AND column_name = 'userAgent'
        ),
        'ALTER TABLE refresh_token RENAME COLUMN userAgent TO user_agent',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @schema_name
              AND table_name = 'refresh_token'
              AND column_name = 'revokedAt'
        ),
        'ALTER TABLE refresh_token RENAME COLUMN revokedAt TO revoked_at',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
