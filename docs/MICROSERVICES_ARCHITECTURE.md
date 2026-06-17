# Doctor Availability Hub Microservices Architecture

This document defines the target microservices split for Doctor Availability Hub. The current application is still a working monolith, so the safe migration path is to extract services one by one while keeping the frontend and user flow stable.

## Target Services

| Service | Port | Owns | Main APIs | Database |
| --- | ---: | --- | --- | --- |
| Config Service | 8888 | Shared service configuration and config repo inspection | `/config/**` | None |
| Eureka Service | 8761 | Service registry and discovery dashboard | `/eureka/**` | None |
| API Gateway | 8080 | Routing, CORS, public entry point | `/auth/**`, `/doctor/**`, `/patient/**`, `/admin/**` routes | None |
| Auth Service | 8081 | Login, register, JWT, refresh tokens, sessions, CSRF | `/auth/**` | `dhub_auth` |
| Doctor Service | 8082 | Doctor profiles, hospitals, doctor certificate/photo metadata | `/doctor/**`, `/hospital/**` | `dhub_doctor` |
| Patient Service | 8083 | Patient profiles and patient-facing search orchestration | `/patient/**`, `/patient/search/**` | `dhub_patient` |
| Availability Service | 8084 | Weekly schedules, day-specific availability messages/status | `/doctoravailability/**`, `/doctor-weekly-schedule/**` | `dhub_availability` |
| Notification Service | 8085 | Patient subscriptions, care messages, unread count | `/subscription/**`, `/notifications/**` | `dhub_notification` |
| Admin Service | 8086 | Admin dashboard, doctor verification decisions, user management orchestration | `/admin/**` | Reads/writes through service APIs; owns admin audit records later |
| Prometheus | 9090 | Metrics scraping and service health history | `/graph`, `/targets` | Local volume |
| Grafana | 3001 | Monitoring dashboards and operational views | `/` | Local volume |
| Loki | 3101 | Centralized log storage | `/ready`, `/loki/api/v1/query` | Local volume |
| Promtail | 9080 | Docker log shipping into Loki | `/ready` | None |
| Frontend | 3000 | React UI | Browser app | None |

## Why This Split

The app has natural business boundaries:

- Central configuration should be owned in one place so service settings do not drift.
- Services should register with a discovery server instead of depending only on hardcoded hostnames.
- Auth changes slowly and must be secure, so it should be isolated.
- Doctor and patient flows are easier to recognize when they live in separate services.
- Doctor Service owns hospital dropdowns because doctor registration/profile depends on hospital data.
- Patient Service owns patient profile and patient-facing search coordination.
- Availability changes frequently and is the highest traffic workflow.
- Notifications/subscriptions can grow independently later with SMS, email, or push.
- Admin approval/reporting should not be mixed into patient-facing request paths.

## Data Ownership Rules

Each microservice owns its own database schema. Other services must not directly query another service database.

| Data | Owner |
| --- | --- |
| `auth_user`, `refresh_token` | Auth Service |
| `doctor`, `hospital`, certificate/photo metadata | Doctor Service |
| `patient` | Patient Service |
| `doctor_availability`, `doctor_weekly_schedule` | Availability Service |
| `patient_subscription`, `notification_log` | Notification Service |
| Admin audit/events | Admin Service |

For the first migration phase, we can keep one MySQL server with multiple databases. Later, each database can move to separate managed database instances if needed.

Schema changes for database-owning services are managed with Flyway versioned migrations under each service's `src/main/resources/db/migration` folder. Hibernate should validate the schema (`ddl-auto=validate`) instead of creating or updating production tables automatically.

## Inter-Service Communication

Use synchronous HTTP first because the app is still small and easier to debug.
Current implementation uses Eureka discovery with OpenFeign clients for most JSON service-to-service calls.
Critical Feign calls in `auth-service`, `patient-service`, and `availability-service` are now protected with Resilience4j-backed circuit breakers and default client timeouts.
The API Gateway proxy layer uses request timeouts, a Resilience4j-backed circuit breaker, and round-robin Eureka instance selection for `lb://` routes.
The gateway and service layers now propagate `X-Request-Id`, place it into MDC for logging, and expose actuator metrics for circuit breaker visibility.
Prometheus now scrapes `/actuator/prometheus` from each extracted service, and Grafana is provisioned with a starter dashboard for service health, request rate, latency, 5xx errors, and circuit breaker state.
The API Gateway now validates signed JWT access tokens on protected routes and applies basic role checks before proxying doctor, patient, availability, and admin paths.
Loki and Promtail are now part of the observability layer so service metrics, service cards, and request-correlated logs can be used together from Grafana.

Recommended calls:

- Services import shared config from Config Service using Spring Cloud Config Client.
- Config Service serves the native config repository from `services/config-service/src/main/resources/config-repo`.
- Services register themselves with Eureka Service for discovery.
- Availability Service calls Doctor Service to verify doctor profile details.
- Patient Search flow calls Doctor Service and Availability Service.
- Notification Service receives availability-change events from Availability Service.
- Admin Service calls Auth Service for user/account state and doctor verification decisions.
- Admin Service calls Doctor Service to sync doctor profile verification status and enrich approval screens.

Later, add asynchronous events through RabbitMQ/Kafka:

- `DoctorApproved`
- `DoctorAvailabilityUpdated`
- `PatientSubscribedToDoctor`
- `NotificationCreated`

## Frontend Routing

The frontend should call only the API Gateway in production:

```text
VITE_API_BASE_URL=https://api.your-domain.com
```

Gateway route examples:

| Frontend request | Gateway forwards to |
| --- | --- |
| `/auth/**` | Auth Service |
| `/doctor/**`, `/hospital/**` | Doctor Service |
| `/patient/**`, `/patient/search/**` | Patient Service |
| `/doctoravailability/**`, `/doctor-weekly-schedule/**` | Availability Service |
| `/subscription/**`, `/notifications/**` | Notification Service |
| `/admin/**` | Admin Service |

## Migration Order

1. Keep current monolith running as the stable product.
2. Add Config Service so microservice settings have one home.
3. Add Eureka Service so services can register and discover each other.
4. Extract Auth Service first, because every other service depends on identity.
5. Extract Doctor Service next, because doctor profile, hospital, certificate, and photo are central.
6. Extract Patient Service after doctor APIs are stable.
7. Extract Availability Service, because it has clear ownership and high business value.
8. Extract Notification Service after availability events are stable.
9. Extract Admin Service last, because it coordinates across other services.
10. Replace direct frontend backend URL with API Gateway URL.

## Production Notes

- Use one strong JWT issuer from Auth Service.
- Gateway should validate JWT before forwarding protected requests.
- Services should also validate JWT internally, not blindly trust the gateway.
- Never share database credentials between services.
- Add `/actuator/health` per service.
- Add centralized log storage like Loki or ELK after the metrics dashboards are stable.
- Add service-level tests after every extraction.
