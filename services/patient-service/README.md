# Patient Service

Target port: `8083`

Database: `dhub_patient`

Owns:

- Patient profile
- Patient dashboard profile data
- Patient-facing doctor search orchestration

Current implementation:

- `/patient/`
- `/patient/{id}`
- `/patient/search`
- `/patient/doctors/search-by-name`
- `/patient/doctors/search-by-hospital`
- `/patient/hospitals/search-by-name`
- `/patient/specializations/search`
- `/patient/cities/search`
- `/patient/doctors/{doctorId}/photo`
- `/internal/status`
- `/actuator/health`

Current role in platform flow:

- Patient registration can now provision patient profiles through this service.
- Patient search now orchestrates doctor lookup plus date availability lookup through other services.

Move from monolith:

- `PatientController`
- `PatientSearchController`
- `PatientService`, `PatientSearchService`
- `Patient`
- patient repository and DTOs

Calls:

- Doctor Service for doctor, hospital, city, photo, and specialization details
- Availability Service for weekly/day-specific availability status
- Notification Service for care update state when needed

Does not own:

- Doctor records
- Hospital records
- Availability records
- Subscription records
- Notification inbox rows
