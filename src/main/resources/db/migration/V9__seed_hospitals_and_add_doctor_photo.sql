ALTER TABLE doctor
  ADD COLUMN photo_file_name VARCHAR(255) NULL,
  ADD COLUMN photo_storage_path VARCHAR(500) NULL;

INSERT INTO hospital (hospital_name, address, city)
SELECT 'Apollo Hospital', 'Bannerghatta Road', 'Bengaluru'
WHERE NOT EXISTS (
  SELECT 1 FROM hospital WHERE LOWER(hospital_name) = LOWER('Apollo Hospital')
);

INSERT INTO hospital (hospital_name, address, city)
SELECT 'Fortis Hospital', 'Cunningham Road', 'Bengaluru'
WHERE NOT EXISTS (
  SELECT 1 FROM hospital WHERE LOWER(hospital_name) = LOWER('Fortis Hospital')
);

INSERT INTO hospital (hospital_name, address, city)
SELECT 'Manipal Hospital', 'Old Airport Road', 'Bengaluru'
WHERE NOT EXISTS (
  SELECT 1 FROM hospital WHERE LOWER(hospital_name) = LOWER('Manipal Hospital')
);

INSERT INTO hospital (hospital_name, address, city)
SELECT 'Narayana Health City', 'Bommasandra', 'Bengaluru'
WHERE NOT EXISTS (
  SELECT 1 FROM hospital WHERE LOWER(hospital_name) = LOWER('Narayana Health City')
);

INSERT INTO hospital (hospital_name, address, city)
SELECT 'Yashoda Hospital', 'Somajiguda', 'Hyderabad'
WHERE NOT EXISTS (
  SELECT 1 FROM hospital WHERE LOWER(hospital_name) = LOWER('Yashoda Hospital')
);

INSERT INTO hospital (hospital_name, address, city)
SELECT 'Care Hospital', 'Banjara Hills', 'Hyderabad'
WHERE NOT EXISTS (
  SELECT 1 FROM hospital WHERE LOWER(hospital_name) = LOWER('Care Hospital')
);

INSERT INTO hospital (hospital_name, address, city)
SELECT 'Aster CMI Hospital', 'Hebbal', 'Bengaluru'
WHERE NOT EXISTS (
  SELECT 1 FROM hospital WHERE LOWER(hospital_name) = LOWER('Aster CMI Hospital')
);

INSERT INTO hospital (hospital_name, address, city)
SELECT 'KIMS Hospital', 'Secunderabad', 'Hyderabad'
WHERE NOT EXISTS (
  SELECT 1 FROM hospital WHERE LOWER(hospital_name) = LOWER('KIMS Hospital')
);
