# Admin Service

Target port: `8086`

Database: `dhub_admin`

Owns:

- Admin dashboard orchestration
- Admin audit records later
- Admin-only reporting endpoints

Move from monolith:

- `AdminDashboardController`
- admin dashboard aggregation service

Calls:

- Doctor Service for pending doctor verification and approval
- Patient Service for patient counts
- Availability Service for availability summaries
- Notification Service for notification summaries

Important:

- Doctor approval write logic should live in Doctor Service.
- Admin Service should coordinate and audit, not own doctor data.

