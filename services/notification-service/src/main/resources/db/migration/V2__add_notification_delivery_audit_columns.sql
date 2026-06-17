ALTER TABLE notification_log
    ADD COLUMN delivery_channels VARCHAR(100) NULL,
    ADD COLUMN delivery_status VARCHAR(40) NULL,
    ADD COLUMN delivery_error VARCHAR(1000) NULL,
    ADD COLUMN delivered_at DATETIME(6) NULL;

UPDATE notification_log
SET delivery_channels = 'APP',
    delivery_status = notification_status,
    delivered_at = sent_at
WHERE delivery_status IS NULL;
