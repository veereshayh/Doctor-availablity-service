# Microservices Migration Plan

This is the practical step-by-step plan for converting the current monolith into microservices without losing the working demo.

## Current State

The current backend is one Spring Boot application with these boundaries already visible:

- `AuthController`, auth DTOs, JWT/security, refresh tokens
- `DoctorController`, `PatientController`, `HospitalController`
- `DoctorAvailabilityController`, `DoctorWeeklyScheduleController`
- `PatientSearchController`
- `PatientSubscriptionController`, `NotificationController`
- `AdminDashboardController`, `AdminDoctorVerificationController`

That means the code is ready for extraction, but the database and security are still shared.

## Phase 1: Microservice-Ready Monolith

Status: recommended first step.

Actions:

- Keep the current monolith runnable.
- Define service boundaries and ownership.
- Stop adding cross-domain logic directly into controllers.
- Keep APIs stable for the frontend.
- Add package-level cleanup as we touch files.

Outcome:

- The project can be explained as microservice-ready.
- We avoid breaking the app before real user testing.

## Phase 2: Add Config Service

Status: started.

Move:

- Shared service settings into one internal config layer
- Service-specific config files into a shared config repo

New service:

```text
config-service
port: 8888
```

Current progress:

- `services/config-service` now exists as a runnable Spring Boot app.
- It is now enabled as a real Spring Cloud Config Server using the native config repository.
- It exposes `/config/services` and `/config/{fileName}`.
- It exposes Spring Cloud Config endpoints such as `/auth-service/default` and `/api-gateway/default`.
- Shared config files exist for gateway, auth, doctor, patient, availability, notification, and admin services.
- Gateway, Eureka, auth, doctor, patient, availability, notification, and admin services now use optional Spring Cloud Config Client imports.
- Docker microservices topology now includes `config-service`.

## Phase 3: Add Eureka Service

Status: started.

Move:

- Service registration and discovery into one registry
- Eureka client settings into each microservice

New service:

```text
eureka-service
port: 8761
```

Current progress:

- `services/eureka-service` now exists as a runnable Spring Boot Eureka server.
- Service poms now include Eureka client/server wiring with Spring Cloud `2025.1.1`.
- Microservices docker topology now includes `eureka-service`.
- All current services are configured to register with `http://eureka-service:8761/eureka/`.

## Phase 4: Extract Auth Service

Status: started.

Move:

- `AuthController`
- `AuthService`, `AuthServiceImpl`
- JWT/security cookie/session logic
- `AuthUser`, `RefreshToken`, `UserRole`
- auth repositories

New service:

```text
auth-service
port: 8081
database: dhub_auth
```

Frontend impact:

- `/auth/**` goes through API Gateway.
- Login still returns the same user object and cookies/tokens.

Risk:

- Highest risk because every protected page depends on it.

Current progress:

- `services/auth-service` now contains its own Spring Boot auth app.
- Auth Service owns `AuthUser`, `RefreshToken`, roles, JWT generation, cookies, login, refresh, logout, and session revoke endpoints.
- API Gateway forwards `/auth/**` to Auth Service.
- Doctor profile creation is now coordinated through Doctor Service during doctor registration.
- Patient profile creation is now coordinated through Patient Service during patient registration.

## Phase 5: Extract Doctor Service

Move:

- `DoctorController`, `HospitalController`
- Doctor/hospital DTOs, repositories, services
- doctor certificate/photo storage metadata

New service:

```text
doctor-service
port: 8082
database: dhub_doctor
```

Frontend impact:

- Doctor profile and hospital dropdowns stay the same.

Risk:

- Medium risk because patient search and availability need doctor profile data.

## Phase 6: Extract Patient Service

Move:

- `PatientController`
- `PatientSearchController`
- Patient DTOs, repositories, services
- Patient search orchestration logic

Status:

- Done for patient profile creation and patient-facing search orchestration.
- `patient-service` now calls `doctor-service` for doctor and hospital lookup.
- `patient-service` now calls `availability-service` for date-based availability resolution.

New service:

```text
patient-service
port: 8083
database: dhub_patient
```

Important decision:

- Patient Service owns patient profile data.
- Patient Service can call Doctor Service and Availability Service to answer search requests.
- Do not duplicate doctor profile data into Patient Service.

## Phase 7: Extract Availability Service

Move:

- `DoctorAvailabilityController`
- `DoctorWeeklyScheduleController`

Status:

- Started for patient-facing date availability lookup.
- `availability-service` now exposes doctor/date availability resolution APIs used by `patient-service`.
- `availability-service` now owns `doctoravailability` write/read APIs and weekly schedule save/read APIs.
- API Gateway now forwards `/doctoravailability/**`, `/doctor-weekly-schedule/**`, and `/availability/**` to `availability-service`.
- availability DTOs, repositories, services
- `DoctorAvailability`
- `DoctorWeeklySchedule`

New service:

```text
availability-service
port: 8084
database: dhub_availability
```

Important decision:

- Store doctor ID as an external reference.
- Do not duplicate full doctor table here.
- Read doctor display details from Doctor Service when needed.

## Phase 8: Extract Notification Service

Move:

- `PatientSubscriptionController`
- `NotificationController`
- subscription and notification DTOs/repositories/services
- `PatientSubscription`
- `NotificationLog`

New service:

```text
notification-service
port: 8085
database: dhub_notification
```

Recommended improvement:

- Availability Service sends `DoctorAvailabilityUpdated`.
- Notification Service creates unread patient messages for subscribers.

## Phase 9: Extract Admin Service

Move:

- `AdminDashboardController`
- `AdminDoctorVerificationController`
- admin dashboard service

Status:

- Started for dashboard stats, doctor verification decisions, and user enable/disable management.
- `admin-service` now exposes `/admin/dashboard/stats`, `/admin/doctors/pending-verification`, approval/rejection endpoints, and `/admin/users`.
- `admin-service` calls `auth-service` for user counts, account status, and doctor verification state.
- `admin-service` calls `doctor-service` to enrich pending approval rows and sync doctor profile verification status after approve/reject.
- API Gateway now forwards `/admin/**` to `admin-service`.

New service:

```text
admin-service
port: 8086
database: dhub_admin
```

Important decision:

- Auth Service remains the owner of login accounts and doctor verification state.
- Doctor Service remains the owner of doctor profile display details.
- Admin Service coordinates those services instead of directly querying their databases.
- Admin dashboard should continue growing aggregate stats from Patient, Availability, and Notification services.

## Phase 10: API Gateway

Add:

```text
api-gateway
port: 8080
```

Gateway responsibilities:

- Route requests to services.
- Enforce CORS.
- Validate JWT for protected routes.
- Add correlation ID header.
- Keep frontend API URL simple.

## Suggested Repository Shape

```text
doctor-availability-service/
  frontend/
  services/
    config-service/
    eureka-service/
    api-gateway/
    auth-service/
    doctor-service/
    patient-service/
    availability-service/
    notification-service/
    admin-service/
  docs/
  docker-compose.microservices.yml
```

## Definition Of Done For Real Microservices

- Each service has its own Spring Boot app.
- Each service has its own database/schema.
- Each database-owning service has Flyway migrations and runs Hibernate in schema validation mode.
- Docker Compose starts all services.
- Docker Compose waits on real health/readiness checks before starting dependent services.
- Frontend talks only to API Gateway.
- Auth works across all services.
- Existing UAT flow still passes:
  doctor register -> admin approve -> doctor update availability -> patient search -> patient subscribe -> patient receives message.
