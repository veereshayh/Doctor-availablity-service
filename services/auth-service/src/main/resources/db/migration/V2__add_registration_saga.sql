-- Stores durable progress for distributed doctor/patient registration.
-- Status and timestamps allow failed compensations to be found and retried.
CREATE TABLE IF NOT EXISTS registration_saga (
    id VARCHAR(36) NOT NULL,
    username VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    profile_id BIGINT NULL,
    auth_user_id BIGINT NULL,
    profile_created_by_saga BOOLEAN NOT NULL,
    failure_reason VARCHAR(1000) NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

-- Scheduler query uses this index to fetch the oldest failed compensations.
CREATE INDEX idx_registration_saga_status_updated ON registration_saga (status, updated_at);
-- Supports operational lookup of all registration attempts for one username.
CREATE INDEX idx_registration_saga_username ON registration_saga (username);
