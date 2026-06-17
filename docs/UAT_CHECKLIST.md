# UAT Checklist

Use this checklist to manually validate the main Doctor Availability Hub flows on local or staging.

## Before you start

- Backend is running and reachable on `http://localhost:8080`
- Frontend is running and reachable on `http://localhost:3000`
- Admin bootstrap is enabled only if you still need the first admin login in local testing
- Demo hospital data is present

## 1. Doctor registration

- Open `http://localhost:3000/doctor/register`
- Select `Doctor` in the `I am a` field
- Fill all required fields
- Upload a doctor certificate
- Submit the form
- Confirm success toast/message appears
- Confirm doctor is not yet fully approved for verified actions

Expected result:
- Doctor account is created
- Doctor can sign in
- Verification status shows pending until admin approval

## 2. Admin approval

- Open `http://localhost:3000/admin/login`
- Sign in as admin
- Open pending doctor approvals
- Approve the newly created doctor
- Add verification notes if applicable

Expected result:
- Doctor moves from pending to approved
- Doctor can now use doctor-only operational features

## 3. Doctor profile and schedule

- Sign in as the approved doctor
- Open doctor profile
- Confirm doctor name, hospital, city, and photo load correctly
- Open availability page
- Add an availability update with:
  - from date
  - to date
  - from time
  - to time
  - status
  - message for patients
- Save the update

Expected result:
- Success toast appears
- Saved availability can be seen again after refresh
- Doctor photo appears in doctor-facing profile/dashboard where expected

## 4. Patient registration

- Open `http://localhost:3000/patient/register`
- Select `Patient` in the `I am a` field
- Fill all required fields
- Confirm validation messages are friendly if bad data is entered
- Submit the form

Expected result:
- Patient account is created
- Patient can sign in immediately

## 5. Patient search

- Sign in as patient
- Open `Search your doctor`
- Search by doctor name dropdown
- Confirm hospital/city/specialization auto-fill behavior if applicable
- Run a search for the approved doctor

Expected result:
- Matching doctor appears
- Photo appears if doctor uploaded one
- Availability status/message is readable
- Default weekly availability appears when there is no date-specific override

## 6. Care updates subscription

- Open patient `Care Updates`
- Find a doctor by doctor name
- Add a care update subscription

Expected result:
- Success toast appears
- A readable message confirms the subscription, for example:
  - `You will receive updates for Dr. Rajeev.`

## 7. Notification flow

- While patient remains subscribed, sign in as doctor
- Update availability status/message for a future date or range
- Return to patient account
- Open notifications/care messages

Expected result:
- New notification appears for that doctor
- Bell/count updates if unread count exists
- Notification text is understandable for normal users

## 8. Logout and session checks

- Logout as doctor
- Logout as patient
- Try opening a protected page directly after logout

Expected result:
- Doctor routes go to `/doctor/login`
- Patient routes go to `/patient/login`
- Admin routes go to `/admin/login`

## UAT sign-off

Mark each item:

- Pass
- Pass with issue
- Fail

Capture for every issue:

- page URL
- user role
- exact steps
- screenshot
- expected result
- actual result
