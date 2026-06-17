# Doctor Availability Hub

Doctor Availability Hub is a Spring Boot + React application for managing doctor schedules and helping patients find available doctors.

Keep real secrets out of git:

- use local `.env` files only
- do not commit passwords, JWT secrets, keystores, or secret material
- use [`.env.microservices.example`](.env.microservices.example) as the template for the microservices stack

The current MVP includes:

- Doctor registration with certificate upload and admin approval
- Doctor photo upload
- Doctor weekly schedule management
- Patient doctor search by name, hospital, specialization, and city
- Patient care update subscriptions
- In-app care messages with unread/read status
- Patient dashboard language switcher for English/Kannada
- JWT/cookie auth with CSRF protection
- MySQL persistence with Flyway migrations

## Tech Stack

- Backend: Java 17, Spring Boot 4, Spring Security, Spring Data JPA, Flyway
- Frontend: React 19, Vite, Redux Toolkit, MUI, Tailwind CSS
- Database: MySQL 8
- Packaging: Docker and Docker Compose

## Microservices Direction

The current MVP runs as a stable Spring Boot monolith, but the project now has a documented microservices target architecture.

See:

- [Microservices Architecture](docs/MICROSERVICES_ARCHITECTURE.md)
- [Microservices Migration Plan](docs/MICROSERVICES_MIGRATION_PLAN.md)
- [Target Docker Compose Topology](docker-compose.microservices.yml)

Target services:

- Config Service
- Eureka Service
- API Gateway
- Auth Service
- Doctor Service
- Patient Service
- Availability Service
- Notification Service
- Admin Service
- Prometheus
- Grafana
- Loki
- Promtail

For development, keep using the current monolith until each service is extracted and tested one by one.

### Microservices Skeleton

The `services/` folder now contains runnable Spring Boot skeletons for:

- `dhub-common`
- `config-service`
- `eureka-service`
- `api-gateway`
- `auth-service`
- `doctor-service`
- `patient-service`
- `availability-service`
- `notification-service`
- `admin-service`

Compile one service:

```powershell
.\mvnw.cmd -q -f services\pom.xml -pl doctor-service -am -DskipTests compile
```

`dhub-common` is a shared microservice support module for duplicated infrastructure code such as request correlation and Feign request-id propagation. Use the `services\pom.xml` reactor with `-pl <service> -am` so Maven builds the common module together with the selected service.

Validate the target microservices Docker topology:

```powershell
docker compose -f docker-compose.microservices.yml config
```

Run the target microservices topology with monitoring:

```powershell
copy .env.microservices.example .env
docker compose -f docker-compose.microservices.yml up --build
```

Run the microservices API Gateway with HTTPS enabled:

```powershell
New-Item -ItemType Directory -Force secrets
keytool -genkeypair -alias dhub-gateway -keyalg RSA -keysize 2048 -storetype PKCS12 -keystore secrets\gateway-keystore.p12 -validity 3650 -storepass "change-this-password" -dname "CN=localhost, OU=DHUB, O=DHUB, L=Local, S=Local, C=IN"
docker compose --env-file .env -f docker-compose.microservices.yml -f docker-compose.microservices.tls.yml up --build
```

For HTTPS mode, set `GATEWAY_SERVER_PORT=8443`, `GATEWAY_TLS_ENABLED=true`, `GATEWAY_HEALTH_SCHEME=https`, `APP_GATEWAY_REQUIRE_HTTPS=true`, `APP_COOKIES_SECURE=true`, and point `VITE_API_BASE_URL` / `VITE_MANAGEMENT_BASE_URL` to the HTTPS gateway URL.

The microservices compose file now includes readiness-based container health checks and `depends_on` health conditions to reduce startup race conditions between MySQL, Config Server, Eureka, databases, extracted services, frontend, and monitoring.

The skeleton services expose:

```text
/actuator/health
/actuator/health/readiness
/internal/status
/actuator/prometheus
```

Database-owning services keep schema changes in:

```text
services/auth-service/src/main/resources/db/migration
services/doctor-service/src/main/resources/db/migration
services/patient-service/src/main/resources/db/migration
services/availability-service/src/main/resources/db/migration
```

`notification-service` owns `patient_subscription` and `notification_log` with Flyway migrations under `services/notification-service/src/main/resources/db/migration`.

See [Schema Migrations](docs/SCHEMA_MIGRATIONS.md) for the baseline migration inventory and migration rules.

The config service is a Spring Cloud Config Server backed by:

```text
services/config-service/src/main/resources/config-repo
```

Spring Cloud Config endpoints include:

```text
/{application}/default
/{application}/{profile}
```

For example:

```text
http://localhost:8888/auth-service/default
http://localhost:8888/api-gateway/default
```

The config service also keeps helper endpoints for quick inspection:

```text
/config/services
/config/{fileName}
```

Business logic has started moving into the extracted services:

- `auth-service` owns login/session/JWT flow
- `doctor-service` owns doctor profile and hospital lookup
- `patient-service` owns patient profile and patient-facing search orchestration
- `availability-service` now exposes date-based availability lookup used by `patient-service`
- `admin-service` now orchestrates admin dashboard stats, doctor verification decisions, and user enable/disable management through auth-service and doctor-service
- database-owning microservices now use Flyway versioned migrations and Hibernate schema validation instead of automatic schema updates
- database-owning microservices now use separate runtime and Flyway migration DB users with privileges limited to each service database
- `doctor-service` can use Redis-backed shared cache for high-repeat dropdown/autocomplete inputs such as doctor names, hospital names, cities, and specializations; set `DOCTOR_CACHE_TYPE=redis` in Docker or `SPRING_CACHE_TYPE=simple` for local fallback
- service-to-service JSON calls are now moving through Eureka + OpenFeign instead of hand-written HTTP client code
- repeated request correlation and Feign request-id forwarding code now lives in `dhub-common`
- services now optionally import centralized configuration from Config Service through Spring Cloud Config Client
- critical Feign calls now have default timeouts and Resilience4j-backed circuit breaker fallbacks in the main extracted services
- api-gateway proxy routes now use request timeouts, a Resilience4j-backed circuit breaker, and round-robin selection for Eureka `lb://` service instances
- gateway and services now propagate `X-Request-Id`, log it through MDC, and expose actuator metrics for operational visibility
- Prometheus now scrapes all extracted services and Grafana provisions a starter microservices overview dashboard automatically
- Loki and Promtail now collect Docker/container logs so Grafana can correlate metrics with log streams
- auth-service now supports production-oriented admin bootstrap settings, secure cookie controls, and JWT secret validation
- api-gateway now validates JWT access tokens and blocks role-mismatched access before forwarding protected requests
- api-gateway now rate-limits auth login, register, and refresh requests at the edge before forwarding to auth-service
- api-gateway now forwards `/admin/**` to `admin-service`, while auth-service remains the owner of user accounts and doctor verification state

Current log handling for microservices:

- logs are written to console/stdout
- Docker can aggregate them with `docker compose logs`
- Loki stores centralized container logs
- Promtail ships Docker logs into Loki
- Grafana can query Loki logs alongside Prometheus metrics

Current monitoring for microservices:

- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3001`
- Loki: `http://localhost:3101`
- Promtail: `http://localhost:9080`
- default Grafana user: `admin`
- set `GRAFANA_ADMIN_PASSWORD` in `.env` before startup
- starter dashboard: `Doctor Availability Hub Microservices Overview`
- actuator metrics scrape endpoint per service: `/actuator/prometheus`

Useful Loki queries:

```logql
{service="api-gateway"}
{service="auth-service", level="ERROR"}
{compose_service=~".*"} |= "requestId=request-id-value"
```

In the Grafana dashboard:

- use the `Compose Service` variable for `api-gateway`, `auth-service`, or any other service
- use the `Request ID` textbox to trace one request across the selected service or all services
- Promtail now extracts `service` and `level` labels from the Spring log format to make Loki filtering cleaner

The monolith still remains the fuller feature-complete app while the rest of the service boundaries continue to be extracted and verified.

## Quick Start With Docker

This is the recommended way to test the app on another machine.

### Requirements

- Docker Desktop
- Docker Compose

### Run

From the project root:

```powershell
copy .env.example .env
docker compose up --build
```

Open:

- Frontend: `http://localhost:3000`
- Backend: `http://localhost:8080`
- Health check: `http://localhost:8080/actuator/health`

Default admin for local Docker testing:

- Username: `admin`
- Password: `admin123`

Important: change these values in `.env` before sharing a demo outside your laptop.

### Stop

```powershell
docker compose down
```

To remove the database and uploaded files too:

```powershell
docker compose down -v
```

### Fresh Install Smoke Test

Use this to prove the app can start without your existing local database or Docker volumes. It runs on separate ports and does not touch the normal Docker app.

```powershell
docker compose -f docker-compose.yml -f docker-compose.fresh.yml -p dhubfresh up -d --build
curl http://localhost:8180/actuator/health
```

Open:

- Fresh frontend: `http://localhost:3100`
- Fresh backend: `http://localhost:8180`

Clean it up when done:

```powershell
docker compose -f docker-compose.yml -f docker-compose.fresh.yml -p dhubfresh down -v
```

## Local Development Without Docker

### Requirements

- Java 17
- Node.js 20+
- MySQL 8

### Database

Create the database:

```sql
CREATE DATABASE doctoravailabilityservice;
```

Default local database settings are in:

```text
src/main/resources/application-dev.properties
```

Default values:

- URL: `jdbc:mysql://localhost:3306/doctoravailabilityservice`
- Username: `root`
- Password: `root123`

If your machine uses different MySQL credentials, update `application-dev.properties` or set environment variables.

### Backend

From the project root:

```powershell
.\mvnw.cmd -DskipTests compile
.\mvnw.cmd spring-boot:run
```

Backend runs on:

```text
http://localhost:8080
```

### Frontend

From `frontend`:

```powershell
npm install
npm run dev
```

Frontend runs on:

```text
http://localhost:3000
```

If the backend is not on `http://localhost:8080`, create `frontend/.env`:

```text
VITE_API_BASE_URL=http://localhost:8080
VITE_MANAGEMENT_BASE_URL=http://localhost:8080
```

## Main Demo Flow

Use this flow for pilot testing:

1. Open `http://localhost:3000`.
2. Register a doctor and upload a certificate.
3. Login as admin and approve the doctor certificate.
4. Login as doctor.
5. Upload doctor photo.
6. Open doctor schedule and update `My Weekly Schedule`.
7. Register/login as patient.
8. Search doctor by name, hospital, specialization, or city.
9. Add a care update subscription.
10. Update doctor schedule/message.
11. Check patient `Care Messages`.

## Environment Variables

For Docker, copy:

```powershell
copy .env.example .env
```

Common values:

```text
MYSQL_DATABASE=doctoravailabilityservice
MYSQL_ROOT_PASSWORD=root123
MYSQL_PORT=3307
BACKEND_PORT=8080
FRONTEND_PORT=3000
VITE_API_BASE_URL=http://localhost:8080
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://127.0.0.1:3000
JWT_SECRET=change-this-dev-secret-at-least-32-characters-long
ADMIN_BOOTSTRAP_ENABLED=true
ADMIN_BOOTSTRAP_USERNAME=admin
ADMIN_BOOTSTRAP_PASSWORD=admin123
LOGGING_LEVEL_ROOT=INFO
LOGGING_LEVEL_COM_DOCTORAVAILABILITY=INFO
SPRING_JPA_SHOW_SQL=false
```

Do not use the example `JWT_SECRET` or admin password for a real deployment.

## Useful Commands

Backend compile:

```powershell
.\mvnw.cmd -q -DskipTests compile
```

Focused backend tests:

```powershell
.\mvnw.cmd -q "-Dtest=PatientSearchServiceImplTest,NotificationServiceImplTest" test
```

Frontend build:

```powershell
cd frontend
npm run build
```

Frontend E2E tests:

```powershell
cd frontend
npx playwright install chromium
npm run test:e2e
```

Seed local load-test data:

```powershell
cd frontend
npm run seed:load
```

Default seed size is 100 doctors, 1,000 patients, 7 availability days per doctor, and 1 subscription per patient. This writes directly to the local Docker MySQL database for speed, so use it only for local load testing.

Smaller test run:

```powershell
cd ..
.\scripts\seed-local-load-data.ps1 -Doctors 10 -Patients 50 -AvailabilityDays 3
```

Reset old generated load data before reseeding:

```powershell
.\scripts\seed-local-load-data.ps1 -Doctors 100 -Patients 1000 -AvailabilityDays 7 -ClearExistingLoadData
```

Override E2E URLs if needed:

```powershell
$env:E2E_BASE_URL="http://localhost:3000"
$env:E2E_API_URL="http://localhost:8080"
npm run test:e2e
```

Docker rebuild:

```powershell
docker compose up --build
```

## Production Readiness Notes

This project is currently MVP/pilot-ready, not fully production-ready.

Use [docs/PRODUCTION_ENV_SETUP.md](docs/PRODUCTION_ENV_SETUP.md) when preparing a real deployment.

Before using with real patients, complete:

- Deploy to a real cloud/server environment
- Replace demo admin credentials and disable admin bootstrap after first admin creation
- Use a strong JWT secret and dedicated non-root database user
- Configure HTTPS and real domain-based CORS
- Review role-based API access
- Add backup strategy for MySQL and uploaded files
- Connect real SMS/email/push vendors by setting notification webhook provider URLs in production
- Run testing on a clean machine or VM

## Copyright

Copyright All Rights Reserved (c) DHUB YalageriVeeresha
