# Auth Service

Target port: `8081`

Database: `dhub_auth`

Owns:

- Login
- Registration entry point
- JWT creation and validation
- Refresh tokens
- CSRF/session support
- User role identity

Current implementation:

- `/auth/register`
- `/auth/login`
- `/auth/refresh`
- `/auth/logout`
- `/auth/logout-all`
- `/auth/sessions`
- `/auth/csrf`
- `/internal/status`
- `/actuator/health`

Cross-service behavior:

- Doctor registration now provisions a doctor profile through `doctor-service` when `doctorId` is not already supplied.
- Patient registration now provisions a patient profile through `patient-service` when `patientId` is not already supplied.
- Auth keeps only the returned `doctorId` reference.

Move from monolith:

- `AuthController`
- `AuthService`, `AuthServiceImpl`
- `AuthUser`, `RefreshToken`, `UserRole`
- auth repositories
- JWT/security classes that are auth-service specific

Important:

- Other services should validate JWTs but should not own login/session state.
- Doctor and patient profile creation is not stored in this service. Auth keeps only `doctorId` and `patientId` references.
