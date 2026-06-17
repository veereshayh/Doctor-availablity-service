# Schema Migrations

Microservice database schemas are managed by Flyway. Database-owning services keep baseline migration scripts under each service's `src/main/resources/db/migration` folder.

## Baseline Migrations

| Service | Database | Baseline file | Tables |
| --- | --- | --- | --- |
| auth-service | `dhub_auth` | `services/auth-service/src/main/resources/db/migration/V1__init_auth_schema.sql` | `auth_user`, `refresh_token` |
| doctor-service | `dhub_doctor` | `services/doctor-service/src/main/resources/db/migration/V1__init_doctor_schema.sql` | `hospital`, `doctor` |
| patient-service | `dhub_patient` | `services/patient-service/src/main/resources/db/migration/V1__init_patient_schema.sql` | `patient` |
| availability-service | `dhub_availability` | `services/availability-service/src/main/resources/db/migration/V1__init_availability_schema.sql` | `doctor_availability`, `doctor_weekly_schedule` |
| notification-service | `dhub_notification` | `services/notification-service/src/main/resources/db/migration/V1__init_notification_schema.sql` | `patient_subscription`, `notification_log` |

## Rules

- Never edit an already-applied migration in a shared or production database.
- Add new changes as `V2__...`, `V3__...`, and so on.
- Keep `spring.jpa.hibernate.ddl-auto=validate` for database-owning services so Hibernate catches migration/entity drift.
- Runtime services should connect with the app DB user; Flyway should connect with the service-specific migration DB user.
- Use `docker compose -f docker-compose.microservices.yml down -v` only for local clean-slate testing because it deletes local database volumes.

## Local Validation

Build the service reactor:

```powershell
.\mvnw.cmd -q -f services\pom.xml -DskipTests package
```

Run focused tests through the reactor when a service depends on `dhub-common`:

```powershell
.\mvnw.cmd -q -f services\pom.xml -pl doctor-service -am test
```

Validate Compose wiring:

```powershell
docker compose -f docker-compose.microservices.yml config --quiet
```
