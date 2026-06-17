# Availability Service

Target port: `8084`

Database: `dhub_availability`

Owns:

- Doctor weekly schedule
- Date-specific availability updates
- Available/unavailable status
- Patient-facing availability message

Move from monolith:

- `DoctorAvailabilityController`
- `DoctorWeeklyScheduleController`
- `DoctorAvailabilityService`, `DoctorWeeklyScheduleService`
- `DoctorAvailability`, `DoctorWeeklySchedule`
- availability repositories and DTOs

Calls:

- Doctor Service to verify doctor identity and display doctor details
- Notification Service or event bus when availability changes

Current implementation:

- `/doctoravailability/`
- `/doctoravailability/{id}`
- `/doctoravailability/doctor/{doctorId}`
- `/doctor-weekly-schedule/`
- `/availability/doctor/{doctorId}`
- `/availability/search`
- `/internal/status`
- `/actuator/health`
