# Hospital Demo Script

## Demo Purpose
Show how the application helps a hospital:

- publish the latest doctor availability
- reduce patient confusion before hospital visits
- recommend another suitable doctor when the first doctor is unavailable
- send clear patient-facing update messages

## Demo Accounts

### Doctor Demo
- Username: `doctor.demo`
- Password: `Doctor@123`

### Patient Demo
- Username: `patient.demo`
- Password: `Patient@123`

### Admin Demo
- Use your existing admin account if one already exists.
- If you do not have one, temporarily enable admin bootstrap in `application-dev.properties`, start once, log in, then turn it off again.

## Demo Data Included

### Hospitals
- Apollo Central Hospital
- Care City Hospital
- Yashoda Specialty Clinic

### Doctors
- Dr Ananya Reddy, Cardiology
- Dr Vikram Rao, Cardiology
- Dr Neha Sharma, Dermatology
- Dr Arjun Menon, Orthopedics
- Dr Meera Kapoor, Pediatrics

### Demo Patient
- Kavya Srinivas

## Recommended Demo Order

1. Start with Admin Dashboard
2. Show Doctor Dashboard
3. Show Patient Availability Check
4. Show Care Message result
5. Return to Admin Dashboard summary

## What To Say During The Demo

### 1. Admin Dashboard
Open the admin account first.

Say:
"This screen gives the hospital a quick daily snapshot. They can immediately see how many doctors are available today, how many are unavailable, and how many patient updates were sent."

Click:
- `Dashboard`
- briefly point to:
  - Doctors Registered
  - Available Today
  - Unavailable Today
  - Patient Alerts Sent

### 2. Doctor Dashboard
Log in as `doctor.demo`.

Say:
"Each doctor can maintain only their own schedule and profile. This helps the hospital keep live doctor availability accurate without depending on manual phone calls."

Click:
- `My Schedule`
- show one existing schedule
- open add/update form
- show patient message field

Say:
"The doctor can also leave a simple note for patients, for example: 'Available after 4 PM' or 'On leave until Friday.'"

### 3. Patient Dashboard
Log in as `patient.demo`.

Say:
"Now from the patient side, instead of calling the hospital or visiting without certainty, the patient can check availability in advance."

Click:
- `Check Availability`

### 4. Availability Search Flow
Use one of these demo searches:

#### Option A: Available doctor
- Doctor Name: `Dr Ananya Reddy`
- Appointment Date: choose the demo available date shown in data

Say:
"If the selected doctor is available, the patient sees the hospital, hours, and doctor message immediately."

#### Option B: Unavailable doctor with recommendation
- Doctor Name: `Dr Arjun Menon`
- Appointment Date: choose the date where he is marked unavailable

Say:
"If the selected doctor is unavailable, the application first checks the same hospital and same specialization, then the same city and same specialization, and shows the nearest suitable option."

Point to:
- unavailable message
- alternate doctor card
- hospital name
- address
- city
- available hours
- doctor message

### 5. Care Messages
Open `Care Messages`.

Say:
"Whenever availability changes or a matching update is generated, the patient gets a clear care message here. This improves communication and reduces missed visits."

## Short 2-Minute Version

If the hospital manager is busy, use this shorter flow:

1. Admin Dashboard: show available/unavailable counts
2. Doctor Dashboard: show schedule update and patient message field
3. Patient Check Availability: search unavailable doctor
4. Show alternate doctor recommendation
5. Show Care Messages

## Demo Talking Points For Hospital Manager

- "Patients often travel without knowing whether the doctor is available."
- "This system helps the hospital publish current doctor availability in a simple way."
- "If one doctor is unavailable, the patient immediately sees another suitable option."
- "Doctors can add short patient-friendly notes without technical steps."
- "The hospital admin gets a quick daily overview of doctor availability and patient communication."

## Closing Pitch

Use this closing line:

"The goal of this system is not only to display doctor availability, but to reduce patient uncertainty, improve hospital communication, and help the front desk handle fewer manual availability calls."

## Demo Checklist Before Meeting

- Backend is running
- Frontend is running
- Demo data has been refreshed
- `doctor.demo` login works
- `patient.demo` login works
- Admin login works
- One available search is tested
- One unavailable search with recommendation is tested
- Care Messages page shows data
