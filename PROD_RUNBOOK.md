# Production Runbook

## Profiles

Run with:
- `SPRING_PROFILES_ACTIVE=prod`

Local/dev default is `dev` (see `src/main/resources/application.properties`).

## Required Environment Variables (prod)

Database:
- `DB_URL` Example: `jdbc:mysql://YOUR_DB_HOST:3306/doctoravailabilityservice`
- `DB_USERNAME`
- `DB_PASSWORD`

JWT:
- `JWT_SECRET` (long random secret, keep private)
- Optional: `JWT_EXPIRATION_MS`
- Optional: `JWT_REFRESH_EXPIRATION_MS`

Cookie domain (optional, recommended in real prod):
- `AUTH_COOKIE_DOMAIN` Example: `yourdomain.com`

CORS (required for browser frontend):
- `CORS_ALLOWED_ORIGINS` Example: `https://app.yourdomain.com`

Redis-backed auth protection:
- `AUTH_SECURITY_REDIS_ENABLED=true`
- `REDIS_HOST`
- `REDIS_PORT`
- Optional: `REDIS_PASSWORD`
- Optional: `REDIS_TIMEOUT`

Local Redis helper:
- `.\scripts\run-redis-local.ps1`
- then run app with `.\scripts\smoke-auth-redis.ps1`

Initial admin bootstrap (one-time):
- `ADMIN_BOOTSTRAP_ENABLED=true`
- `ADMIN_BOOTSTRAP_USERNAME`
- `ADMIN_BOOTSTRAP_PASSWORD`

Server port:
- Optional: `PORT` (default `8080`)

HTTPS (required by prod profile as configured):
- `SSL_KEYSTORE_PATH` Example: `C:\certs\server.p12`
- `SSL_KEYSTORE_PASSWORD`
- Optional: `SSL_KEYSTORE_TYPE` (default `PKCS12`)
- `SSL_KEY_ALIAS`

Local dev certificate (optional helper):
- A self-signed keystore can be generated at `certs/server.p12` with:
  - password: `changeit`
  - alias: `server`

## Actuator

Endpoints:
- Public: `GET /actuator/health`, `GET /actuator/health/**`, `GET /actuator/info`
- Auth required: `/actuator/**` is `ADMIN` only (including `/actuator/metrics/**` and `/actuator/prometheus`)

Prod settings also hide health details:
- `management.endpoint.health.show-details=never`
- `management.endpoint.health.show-components=never`

In prod, actuator runs on a separate port:
- `management.server.port=9090`

Prometheus metric added for auth hardening:
- `auth_security_events_total`
  - tags:
    - `event=rate_limited|login_failed|login_locked|login_succeeded`
    - `endpoint=/auth/login|/auth/register|/auth/refresh`

Structured logs:
- Console logs now include stable key/value fields:
  - `ts`
  - `level`
  - `app`
  - `requestId`
  - `thread`
  - `logger`
  - `msg`
- Incoming request correlation header:
  - `X-Request-ID`

## CSRF (Cookie Auth)

CSRF protection is enabled (double-submit cookie).

Client rule:
- Call `GET /auth/csrf` once to receive `XSRF-TOKEN` cookie.
- Send `X-XSRF-TOKEN` header for every `POST/PUT/DELETE` request.

The provided Postman collection auto-attaches this header when the cookie exists.

## Database Migrations

Flyway is enabled in prod. On first start it will run migrations in:
- `src/main/resources/db/migration`

If your DB was previously created by Hibernate (`ddl-auto=update`), the `auth_user.role` column may be a MySQL `ENUM`
that does not include `ADMIN`. In that case, the one-time admin bootstrap can fail with:
`Data truncated for column 'role'`.

Fix (run once):
```sql
ALTER TABLE auth_user MODIFY COLUMN role VARCHAR(20) NOT NULL;
```
Or start from a fresh database and let Flyway create the schema from migrations.

Production recommendation:
- keep `spring.jpa.hibernate.ddl-auto=validate` (already set in `application-prod.properties`)
- apply schema changes only via new Flyway migrations
- use Redis for auth protection state in multi-instance deployments

## Backup / Restore

MySQL backup example:
```powershell
mysqldump -h YOUR_DB_HOST -u YOUR_DB_USER -p --databases doctoravailabilityservice > doctoravailabilityservice-backup.sql
```

MySQL restore example:
```powershell
mysql -h YOUR_DB_HOST -u YOUR_DB_USER -p < doctoravailabilityservice-backup.sql
```

Production recommendation:
- schedule automated backups
- test restore regularly in a non-prod environment
- keep backups encrypted and access-controlled

Redis note:
- Redis in this app stores security state (rate limits / lockouts), not primary business data
- Redis can be safely ephemeral, but a restart clears current lockout/rate-limit windows

## Secret Management

Do not keep real secrets in `application-prod.properties`.

Move these to environment variables or a secret manager:
- `DB_PASSWORD`
- `JWT_SECRET`
- `SSL_KEYSTORE_PASSWORD`
- `REDIS_PASSWORD`
- admin bootstrap credentials

Recommended options:
- environment variables in deployment platform
- Docker/Kubernetes secrets
- Vault / AWS Secrets Manager / Azure Key Vault / GCP Secret Manager

## Build + Run

Build:
```powershell
cd E:\users\doctor-availability-service\docteravailabiltystatus
.\mvnw -q test
.\mvnw -q package -DskipTests
```

Quick local prod run (recommended):
```powershell
cd E:\users\doctor-availability-service\docteravailabiltystatus
.\scripts\run-prod-local.ps1
```

Run (PowerShell example):
```powershell
$env:SPRING_PROFILES_ACTIVE="prod"
$env:DB_URL="jdbc:mysql://YOUR_DB_HOST:3306/doctoravailabilityservice"
$env:DB_USERNAME="YOUR_DB_USER"
$env:DB_PASSWORD="YOUR_DB_PASSWORD"
$env:JWT_SECRET="YOUR_LONG_RANDOM_SECRET"
$env:ADMIN_BOOTSTRAP_ENABLED="true"
$env:ADMIN_BOOTSTRAP_USERNAME="admin"
$env:ADMIN_BOOTSTRAP_PASSWORD="CHANGE_ME_STRONG"
$env:PORT="8080"
$env:SSL_KEYSTORE_PATH="C:\\certs\\server.p12"
$env:SSL_KEYSTORE_PASSWORD="YOUR_KEYSTORE_PASSWORD"
$env:SSL_KEY_ALIAS="YOUR_ALIAS"

java -jar .\target\docteravailabiltystatus-0.0.1-SNAPSHOT.jar
```

## Maven Download Issues (Windows)

If global `C:\Users\yalageri veeresha\.m2` has permission/lock problems, use a temp local repo:
```powershell
$repo = Join-Path $env:TEMP "m2repo-codex"
.\mvnw -q -U -Dmaven.repo.local=$repo test
```

If you have a corporate proxy, configure:
- `C:\Users\yalageri veeresha\.m2\settings.xml`
