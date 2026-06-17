# Local Mobile And Docker Testing

This guide covers the two environment checks that still need a real-world pass:

- clean Docker install test
- patient flow on a real mobile device

## 1. Clean Docker install test

Goal: confirm the app can start on a fresh environment without depending on your current laptop state.

### Clean-machine checklist

- Use another laptop, VM, or a fresh clone directory
- Install:
  - Docker Desktop
  - Git
- Clone the project
- Copy env file as needed for local Docker testing
- Start with:

```powershell
docker compose up -d --build
```

- Confirm containers start:

```powershell
docker compose ps
```

- Confirm URLs:
  - frontend: `http://localhost:3000`
  - backend: `http://localhost:8080`

- Confirm backend health:

```powershell
curl http://localhost:8080/actuator/health
```

- Login as admin/doctor/patient and verify pages load

### Pass criteria

- No local IDE-only dependencies are required
- App starts from Docker alone
- Login works
- Search works
- Care updates work

### Current note

On this workstation, automated browser flows passed, but the health endpoint returned `503`. Fix that before calling Docker setup fully production-ready.

## 2. Real mobile patient test

Goal: confirm patient-facing flows work on an actual phone browser, not just desktop responsive mode.

### Network setup

- Laptop and phone must be on the same Wi-Fi
- Backend must allow the laptop LAN IP in CORS if you are testing over LAN
- Frontend must be served from a reachable URL

Example LAN URLs:

- frontend: `http://<your-laptop-ip>:3000`
- backend: `http://<your-laptop-ip>:8080`

### Patient mobile test steps

- Open the patient login page on the phone
- Register a new patient
- Confirm field labels and validation messages are readable
- Login as patient
- Search for a doctor
- Select doctor from dropdown
- View doctor card/photo/details
- Subscribe to care updates
- Open notifications/care messages
- Logout and verify redirect behavior

### Mobile pass criteria

- No broken layout on small screen
- Dropdowns are usable by touch
- Time/date fields are usable by touch
- Toasts do not block core actions
- Kannada labels/messages show correctly if enabled
- Search, subscription, and notifications are readable without zooming

## 3. Suggested order

Run the checks in this order:

1. Local frontend + backend smoke check
2. Full local UAT flow
3. Clean Docker install test
4. Real phone patient test
5. Production/staging deployment test
