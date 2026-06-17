$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080'
$stamp = Get-Date -Format 'MMddHHmmss'

function New-Session {
  $session = New-Object Microsoft.PowerShell.Commands.WebRequestSession
  Invoke-RestMethod -Uri "$base/auth/csrf" -Method Get -WebSession $session | Out-Null
  $cookieToken = ($session.Cookies.GetCookies($base) | Where-Object { $_.Name -eq 'XSRF-TOKEN' } | Select-Object -First 1).Value
  return @{ Session = $session; Csrf = $cookieToken }
}

function ConvertTo-FormBody($fields) {
  ($fields.GetEnumerator() | ForEach-Object {
    "{0}={1}" -f [uri]::EscapeDataString([string]$_.Key), [uri]::EscapeDataString([string]$_.Value)
  }) -join '&'
}

function Register-Form($sessionData, $fields) {
  Invoke-RestMethod -Uri "$base/auth/register" -Method Post -WebSession $sessionData.Session -Headers @{ 'X-XSRF-TOKEN' = $sessionData.Csrf } -ContentType 'application/x-www-form-urlencoded' -Body (ConvertTo-FormBody $fields)
}

function Post-Json($sessionData, $path, $body) {
  Invoke-RestMethod -Uri "$base$path" -Method Post -WebSession $sessionData.Session -Headers @{ 'X-XSRF-TOKEN' = $sessionData.Csrf } -ContentType 'application/json' -Body ($body | ConvertTo-Json -Depth 10)
}

function Get-Api($sessionData, $path) {
  Invoke-RestMethod -Uri "$base$path" -Method Get -WebSession $sessionData.Session
}

$doctorSession = New-Session
$doctorName = "UAT Doctor $stamp"
$hospitalName = "UAT Hospital $stamp"
$doctor = Register-Form $doctorSession @{
  username = "uatdoctor$stamp"
  password = 'Password123'
  role = 'DOCTOR'
  doctorName = $doctorName
  specilazation = 'Dental'
  hospitalName = $hospitalName
  city = 'Hyderabad'
}

$patientSession = New-Session
$patient = Register-Form $patientSession @{
  username = "uatpatient$stamp"
  password = 'Password123'
  role = 'PATIENT'
  patientName = "UAT Patient $stamp"
  mobileNumber = '9876543210'
  email = "uatpatient$stamp@example.com"
  city = 'Hyderabad'
  preferredNotificationType = 'PUSH'
  notificationEnabled = 'true'
}

$today = Get-Date -Format 'yyyy-MM-dd'
$availability = Post-Json $doctorSession '/doctoravailability/' @{
  doctorId = $doctor.doctorId
  availableDate = $today
  startTime = '10:00'
  endTime = '17:00'
  availabilityStatus = 'available'
  updatedBy = $doctor.username
  patientMessage = 'UAT doctor is available today.'
}

$searchPath = "/patient/search?doctorId=$($doctor.doctorId)&hospitalName=$([uri]::EscapeDataString($hospitalName))&specilazation=Dental&city=Hyderabad&availableDate=$today"
$search = Get-Api $patientSession $searchPath

$subscription = Post-Json $patientSession '/subscription/' @{
  patientId = $patient.patientId
  doctorId = $doctor.doctorId
  doctorName = $doctorName
  hospitalName = $hospitalName
  specilazation = 'Dental'
  city = 'Hyderabad'
  active = $true
}

$availability2 = Post-Json $doctorSession '/doctoravailability/' @{
  doctorId = $doctor.doctorId
  availableDate = $today
  startTime = '18:00'
  endTime = '20:00'
  availabilityStatus = 'available'
  updatedBy = $doctor.username
  patientMessage = 'UAT evening slot added.'
}

Start-Sleep -Seconds 2
$notifications = Get-Api $patientSession "/notifications/patient/$($patient.patientId)?page=0&size=10&sortBy=sentAt&sortDir=desc"
$unread = Get-Api $patientSession "/notifications/patient/$($patient.patientId)/unread-count"

[pscustomobject]@{
  doctorUsername = $doctor.username
  doctorId = $doctor.doctorId
  doctorVerified = $doctor.doctorVerified
  patientUsername = $patient.username
  patientId = $patient.patientId
  firstAvailabilityId = $availability.id
  searchAvailable = $search.available
  subscriptionId = $subscription.id
  secondAvailabilityId = $availability2.id
  unreadCount = $unread.unreadCount
  latestNotification = $notifications.content[0].message
} | ConvertTo-Json -Depth 8
