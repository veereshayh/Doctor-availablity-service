param(
    [int]$Doctors = 100,
    [int]$Patients = 1000,
    [int]$AvailabilityDays = 7,
    [int]$SubscriptionsPerPatient = 1,
    [string]$MysqlContainer = "dhub-mysql",
    [string]$Database = "doctoravailabilityservice",
    [string]$MysqlUser = "root",
    [string]$MysqlPassword = "root123",
    [switch]$ClearExistingLoadData,
    [switch]$KeepSql
)

$ErrorActionPreference = "Stop"

if ($Doctors -lt 1 -or $Patients -lt 1 -or $AvailabilityDays -lt 1 -or $SubscriptionsPerPatient -lt 1) {
    throw "Doctors, Patients, AvailabilityDays, and SubscriptionsPerPatient must all be at least 1."
}

$batch = "lt" + (Get-Date -Format "yyyyMMddHHmmss")
$sqlPath = Join-Path $env:TEMP "dhub-load-seed-$batch.sql"
$sqlBuilder = [System.Text.StringBuilder]::new()

function Convert-ToLetters([int]$Number) {
    $alphabet = "abcdefghijklmnopqrstuvwxyz"
    $value = $Number
    $letters = ""
    do {
        $letters = $alphabet[$value % 26] + $letters
        $value = [math]::Floor($value / 26) - 1
    } while ($value -ge 0)
    return $letters
}

function Sql([string]$Text) {
    [void]$sqlBuilder.AppendLine($Text)
}

if (Test-Path -LiteralPath $sqlPath) {
    Remove-Item -LiteralPath $sqlPath
}

Sql "SET FOREIGN_KEY_CHECKS = 1;"
Sql "SET @batch = '$batch';"
Sql "START TRANSACTION;"
Sql ""

if ($ClearExistingLoadData) {
    Sql "DELETE FROM notification_log WHERE patient_id IN (SELECT id FROM patient WHERE patient_name LIKE 'Load Patient%') OR doctor_id IN (SELECT doctor_id FROM doctor WHERE doctor_name LIKE 'Load Doctor%');"
    Sql "DELETE FROM patient_subscription WHERE patient_id IN (SELECT id FROM patient WHERE patient_name LIKE 'Load Patient%') OR doctor_id IN (SELECT doctor_id FROM doctor WHERE doctor_name LIKE 'Load Doctor%');"
    Sql "DELETE FROM doctor_availability WHERE doctor_id IN (SELECT doctor_id FROM doctor WHERE doctor_name LIKE 'Load Doctor%');"
    Sql "DELETE FROM auth_user WHERE username LIKE 'lt%\\_doctor\\_%' OR username LIKE 'lt%\\_patient\\_%';"
    Sql "DELETE FROM patient WHERE patient_name LIKE 'Load Patient%';"
    Sql "DELETE FROM doctor WHERE doctor_name LIKE 'Load Doctor%';"
    Sql ""
}

Sql "INSERT INTO hospital (hospital_name, address, city)"
Sql "VALUES ('Apollo Central Hospital', 'MG Road Secunderabad', 'Hyderabad')"
Sql "ON DUPLICATE KEY UPDATE hospital_name = hospital_name;"
Sql ""

$passwordHash = '$2a$10$loadtestplaceholderhashnotforlogin'
$specializations = @("Dental", "Cardiology", "Pediatrics", "Dermatology", "Orthopedics")
$cities = @("Hyderabad", "Bengaluru", "Mysuru", "Mangaluru", "Hubballi")

for ($i = 1; $i -le $Doctors; $i++) {
    $letters = Convert-ToLetters $i
    $doctorName = "Load Doctor $letters"
    $specialization = $specializations[($i - 1) % $specializations.Count]
    $city = $cities[($i - 1) % $cities.Count]
    $username = "$batch`_doctor_$i"

    Sql "INSERT INTO doctor (doctor_name, specilazation, hospital_name, city, hospital_id)"
    Sql "SELECT '$doctorName', '$specialization', 'Apollo Central Hospital', '$city', id FROM hospital WHERE hospital_name = 'Apollo Central Hospital' LIMIT 1;"
    Sql "SET @doctor_id = LAST_INSERT_ID();"
    Sql "INSERT INTO auth_user (username, password, role, doctor_id, patient_id, enabled, doctor_verified, doctor_verification_status, doctor_certificate_file_name, doctor_certificate_storage_path, doctor_verification_notes, doctor_verified_at, doctor_verified_by)"
    Sql "VALUES ('$username', '$passwordHash', 'DOCTOR', @doctor_id, NULL, true, true, 'APPROVED', 'load-test-certificate.pdf', '/load-test/certificate.pdf', 'Local load seed', NOW(), 'load-seed');"

    for ($day = 0; $day -lt $AvailabilityDays; $day++) {
        Sql "INSERT INTO doctor_availability (doctor_id, doctor_name, specilazation, hospital_name, available_date, start_time, end_time, availability_status, patient_message, last_updated_time, updated_by)"
        Sql "VALUES (@doctor_id, '$doctorName', '$specialization', 'Apollo Central Hospital', DATE_ADD(CURDATE(), INTERVAL $day DAY), '10:00:00', '17:00:00', 'available', 'Available as per load test schedule.', NOW(), 'load-seed');"
    }
}

Sql ""

for ($i = 1; $i -le $Patients; $i++) {
    $letters = Convert-ToLetters $i
    $patientName = "Load Patient $letters"
    $city = $cities[($i - 1) % $cities.Count]
    $username = "$batch`_patient_$i"
    $mobile = "9" + $i.ToString("000000000")
    $email = "$batch.patient.$i@example.com"

    Sql "INSERT INTO patient (patient_name, mobile_number, email, city, preferred_notification_type, notification_enabled)"
    Sql "VALUES ('$patientName', '$mobile', '$email', '$city', 'PUSH', true);"
    Sql "SET @patient_id = LAST_INSERT_ID();"
    Sql "INSERT INTO auth_user (username, password, role, doctor_id, patient_id, enabled, doctor_verified, doctor_verification_status)"
    Sql "VALUES ('$username', '$passwordHash', 'PATIENT', NULL, @patient_id, true, false, NULL);"

    for ($sub = 0; $sub -lt $SubscriptionsPerPatient; $sub++) {
        $doctorIndex = (($i + $sub - 1) % $Doctors) + 1
        $doctorLetters = Convert-ToLetters $doctorIndex
        $doctorName = "Load Doctor $doctorLetters"
        Sql "INSERT INTO patient_subscription (patient_id, doctor_id, hospital_name, specilazation, city, required_date, active)"
        Sql "SELECT @patient_id, doctor_id, hospital_name, specilazation, city, NULL, true FROM doctor WHERE doctor_name = '$doctorName' ORDER BY doctor_id DESC LIMIT 1;"
    }
}

Sql "COMMIT;"

Write-Host "Seeding local load data..."
Write-Host "Batch: $batch"
Write-Host "Doctors: $Doctors, Patients: $Patients, Availability days per doctor: $AvailabilityDays, Subscriptions per patient: $SubscriptionsPerPatient"
if ($ClearExistingLoadData) {
    Write-Host "Existing Load Doctor/Load Patient seed data will be cleared first."
}

[System.IO.File]::WriteAllText($sqlPath, $sqlBuilder.ToString(), [System.Text.Encoding]::UTF8)
Get-Content -LiteralPath $sqlPath -Raw | docker exec -i $MysqlContainer mysql "-u$MysqlUser" "-p$MysqlPassword" $Database

Write-Host "Seed complete."
Write-Host "Batch prefix: $batch"
Write-Host "Example doctor username: $batch`_doctor_1"
Write-Host "Example patient username: $batch`_patient_1"
Write-Host "Note: generated auth rows are for local load data only; use the UI/API for real login users."

if (-not $KeepSql) {
    Remove-Item -LiteralPath $sqlPath -Force
} else {
    Write-Host "SQL kept at: $sqlPath"
}
