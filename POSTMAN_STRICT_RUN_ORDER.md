# Postman Strict Run Order (Doctor -> Patient Subscription)

Base URL: `https://localhost:8080`

Use these usernames/passwords:
- Doctor user: `doctor1` / `secret123`
- Patient user: `patient1` / `secret123`

Keep Postman cookie jar enabled.
If you are using the `prod` profile with a self-signed certificate, disable Postman setting:
`Settings -> General -> SSL certificate verification` (turn OFF).

## A) Doctor Setup Flow

0. **Get CSRF Token** (no auth)
   - `GET /auth/csrf`
   - This sets the `XSRF-TOKEN` cookie used for all POST/PUT/DELETE requests.

1. **Register Doctor User** (no auth)
   - `POST /auth/register`
   - Body:
   ```json
   {
     "username": "doctor1",
     "password": "secret123",
     "role": "DOCTER",
     "docterId": 1
   }
   ```

2. **Doctor Login** (no auth)
   - `POST /auth/login`
   - Body:
   ```json
   {
     "username": "doctor1",
     "password": "secret123"
   }
   ```

3. **Create/Update Hospital** (doctor auth required)
   - `POST /hospital/`
   - Example body:
   ```json
   {
     "hospitalName": "Apollo",
     "address": "Main Road",
     "city": "Hyderabad"
   }
   ```

4. **Create/Update Doctor** (doctor auth required)
   - `POST /docter/`
   - Example body:
   ```json
   {
     "docterName": "Dr Ravi",
     "specilazation": "Cardiology",
     "hospitalId": 1,
     "hospitalName": "Apollo",
     "city": "Hyderabad"
   }
   ```

5. **Create Doctor Availability** (doctor auth required)
   - `POST /docteravailability/`
   - Example body:
   ```json
   {
     "docterId": 1,
     "docterName": "Dr Ravi",
     "specilazation": "Cardiology",
     "hospitalName": "Apollo",
     "availableDate": "2026-04-15",
     "startTime": "10:00:00",
     "endTime": "12:00:00",
     "availabilityStatus": "available",
     "updatedBy": "admin"
   }
   ```

## B) Patient Setup Flow

6. **Get CSRF Token** (no auth)
   - `GET /auth/csrf`
   - If you cleared cookies or switched environments, call this again.

7. **Create Patient** (doctor or patient auth required; easiest now: still doctor session)
   - `POST /patient/`
   - Example body:
   ```json
   {
     "patientName": "Suresh",
     "mobileNumber": "9999999999",
     "email": "suresh@gmail.com",
     "city": "Hyderabad",
     "preferredNotificationType": "SMS",
     "notificationEnabled": true
   }
   ```

8. **Register Patient User** (no auth)
   - `POST /auth/register`
   - Body:
   ```json
   {
     "username": "patient1",
     "password": "secret123",
     "role": "PATIENT",
     "patientId": 1
   }
   ```

9. **Patient Login** (no auth)
   - `POST /auth/login`
   - Body:
   ```json
   {
     "username": "patient1",
     "password": "secret123"
   }
   ```

## C) Patient Search -> Subscription Flow

10. **Search by Doctor + Date** (patient auth required)
   - `GET /patient/search?docterId=1&availableDate=2026-04-15`

11. **Search by Name** (patient auth required)
   - `GET /patient/docters/search-by-name?docterName=Ravi`

12. **Create Patient Subscription** (patient auth required)
   - `POST /subscription/`
   - Body:
   ```json
   {
     "patientId": 1,
     "docterId": 1,
     "hospitalName": "Apollo",
     "specilazation": "Cardiology",
     "city": "Hyderabad",
     "requiredDate": "2026-04-15",
     "active": true
   }
   ```

13. **Verify Patient Subscriptions** (patient auth required)
   - `GET /subscription/patient/1`

---

## Quick Troubleshooting
- If you get `401 Unauthorized`, run login again and retry request.
- If you get `403 Forbidden`, likely wrong role/user ownership.
- If IDs mismatch, update Postman variables: `hospitalId`, `docterId`, `patientId`.
