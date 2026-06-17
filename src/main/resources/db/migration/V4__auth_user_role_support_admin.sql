-- Ensure auth_user.role can store ADMIN as well as DOCTER/PATIENT.
-- Some older schemas may have created role as a MySQL ENUM without ADMIN.
ALTER TABLE auth_user
    MODIFY COLUMN role VARCHAR(20) NOT NULL;

