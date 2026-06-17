# Production Environment Setup

Use this checklist before deploying Doctor Availability Hub outside a laptop/demo environment.

## 1. Create the production env file

Copy the example file and replace every placeholder:

```powershell
copy .env.prod.example .env.prod
```

Run production Docker Compose with:

```powershell
docker compose --env-file .env.prod -f docker-compose.yml -f docker-compose.prod.yml up -d --build
```

## 2. Required production values

Set real HTTPS URLs:

```text
VITE_API_BASE_URL=https://api.yourdomain.com
VITE_MANAGEMENT_BASE_URL=https://api.yourdomain.com
CORS_ALLOWED_ORIGINS=https://app.yourdomain.com
AUTH_COOKIE_DOMAIN=yourdomain.com
```

Do not use localhost in production CORS. The backend production profile now requires `CORS_ALLOWED_ORIGINS`.

Use a dedicated app database user, not root:

```text
MYSQL_USER=dhub_app
MYSQL_PASSWORD=<strong app db password>
MYSQL_ROOT_PASSWORD=<strong root password used only by MySQL container setup>
DB_USERNAME=dhub_app
DB_PASSWORD=<same strong app db password>
```

For the microservices stack, use separate non-root users per service:

```text
AUTH_DB_USER=dhub_auth_app
AUTH_DB_PASSWORD=<strong auth db password>
AUTH_MIGRATION_DB_USER=dhub_auth_migrator
AUTH_MIGRATION_DB_PASSWORD=<strong auth migration db password>
DOCTOR_DB_USER=dhub_doctor_app
DOCTOR_DB_PASSWORD=<strong doctor db password>
DOCTOR_MIGRATION_DB_USER=dhub_doctor_migrator
DOCTOR_MIGRATION_DB_PASSWORD=<strong doctor migration db password>
PATIENT_DB_USER=dhub_patient_app
PATIENT_DB_PASSWORD=<strong patient db password>
PATIENT_MIGRATION_DB_USER=dhub_patient_migrator
PATIENT_MIGRATION_DB_PASSWORD=<strong patient migration db password>
AVAILABILITY_DB_USER=dhub_availability_app
AVAILABILITY_DB_PASSWORD=<strong availability db password>
AVAILABILITY_MIGRATION_DB_USER=dhub_availability_migrator
AVAILABILITY_MIGRATION_DB_PASSWORD=<strong availability migration db password>
NOTIFICATION_DB_USER=dhub_notification_app
NOTIFICATION_DB_PASSWORD=<strong notification db password>
NOTIFICATION_MIGRATION_DB_USER=dhub_notification_migrator
NOTIFICATION_MIGRATION_DB_PASSWORD=<strong notification migration db password>
```

## Notification Delivery

In-app notifications are stored in the notification database. External delivery is off by default until a provider is configured.

```text
NOTIFICATION_APP_ENABLED=true
NOTIFICATION_EMAIL_ENABLED=true
NOTIFICATION_EMAIL_PROVIDER=webhook
NOTIFICATION_EMAIL_WEBHOOK_URL=https://your-email-provider.example/send
NOTIFICATION_SMS_ENABLED=true
NOTIFICATION_SMS_PROVIDER=webhook
NOTIFICATION_SMS_WEBHOOK_URL=https://your-sms-provider.example/send
NOTIFICATION_PUSH_ENABLED=true
NOTIFICATION_PUSH_PROVIDER=webhook
NOTIFICATION_PUSH_WEBHOOK_URL=https://your-push-provider.example/send
```

Use `provider=log` in local/staging when you want to verify delivery flow without sending real messages.

In the microservices Docker stack, each MySQL container initializes two users:

- Runtime app user: `SELECT`, `INSERT`, `UPDATE`, and `DELETE` on only that service database.
- Migration user: schema privileges on only that service database, used by Flyway through `SPRING_FLYWAY_USER` / `SPRING_FLYWAY_PASSWORD`.

## Redis Cache

`doctor-service` uses cache for high-repeat lookup inputs such as doctor search, hospital search, city suggestions, and specialization suggestions.

For the microservices Docker stack, enable shared Redis cache with:

```text
DOCTOR_CACHE_TYPE=redis
DOCTOR_REDIS_PASSWORD=<strong Redis password>
DOCTOR_LOOKUP_CACHE_TTL=10m
```

For local development without Redis, use:

```text
SPRING_CACHE_TYPE=simple
```

The Docker stack includes `redis-doctor-cache`, so multiple `doctor-service` instances can share the same lookup cache.

Important: MySQL init scripts run only when the Docker database volume is first created. If you already have local `ms-*-data` volumes, recreate them for a clean privilege test:

```powershell
docker compose -f docker-compose.microservices.yml down -v
docker compose --env-file .env -f docker-compose.microservices.yml up -d --build
```

Generate strong secrets:

```powershell
[Convert]::ToBase64String((1..64 | ForEach-Object { Get-Random -Maximum 256 }))
```

Use that style of random value for:

```text
APP_JWT_SECRET=<64+ character random secret>
SSL_KEYSTORE_PASSWORD=<strong keystore password>
```

Enable the production secret guards:

```text
APP_SECURITY_ALLOW_DEFAULT_DEV_SECRET=false
APP_GATEWAY_ALLOW_DEFAULT_DEV_SECRET=false
APP_GATEWAY_SECURITY_ENABLED=true
```

Keep edge rate limiting enabled at the API Gateway:

```text
APP_GATEWAY_RATE_LIMIT_ENABLED=true
APP_GATEWAY_RATE_LIMIT_LOGIN_PER_MINUTE=20
APP_GATEWAY_RATE_LIMIT_REGISTER_PER_MINUTE=5
APP_GATEWAY_RATE_LIMIT_REFRESH_PER_MINUTE=30
```

These limits protect `/auth/login`, `/auth/register`, and `/auth/refresh` before requests reach auth-service.

## 3. First admin setup

For the first deployment only:

```text
ADMIN_BOOTSTRAP_ENABLED=true
ADMIN_BOOTSTRAP_USERNAME=<your-admin-username>
ADMIN_BOOTSTRAP_PASSWORD=<strong temporary admin password>
```

Start the app once, login with that admin, confirm access, then immediately change the env file:

```text
ADMIN_BOOTSTRAP_ENABLED=false
ADMIN_BOOTSTRAP_USERNAME=
ADMIN_BOOTSTRAP_PASSWORD=
```

Redeploy after disabling bootstrap. Never leave `admin123` or any shared/demo password in production.

## 4. HTTPS

Production profile requires SSL keystore settings:

```text
SSL_KEYSTORE_PATH=C:\certs\server.p12
SSL_KEYSTORE_PASSWORD=<strong keystore password>
SSL_KEYSTORE_TYPE=PKCS12
SSL_KEY_ALIAS=server
```

If TLS terminates at a reverse proxy, keep public traffic HTTPS-only and configure the proxy to forward secure headers.

For the microservices API Gateway, create a PKCS12 keystore and run Compose with the TLS override:

```powershell
New-Item -ItemType Directory -Force secrets
keytool -genkeypair -alias dhub-gateway -keyalg RSA -keysize 2048 -storetype PKCS12 -keystore secrets\gateway-keystore.p12 -validity 3650 -storepass "<strong keystore password>" -dname "CN=api.yourdomain.com, OU=DHUB, O=DHUB, L=Local, S=Local, C=IN"
docker compose --env-file .env -f docker-compose.microservices.yml -f docker-compose.microservices.tls.yml up -d --build
```

Use these microservices values when the gateway itself serves HTTPS:

```text
GATEWAY_SERVER_PORT=8443
GATEWAY_HTTPS_PORT=8443
GATEWAY_TLS_ENABLED=true
GATEWAY_TLS_KEY_STORE_HOST_PATH=./secrets/gateway-keystore.p12
GATEWAY_TLS_KEY_STORE=/run/secrets/gateway-keystore.p12
GATEWAY_TLS_KEY_STORE_PASSWORD=<strong keystore password>
GATEWAY_TLS_KEY_STORE_TYPE=PKCS12
GATEWAY_TLS_KEY_ALIAS=dhub-gateway
GATEWAY_HEALTH_SCHEME=https
APP_GATEWAY_REQUIRE_HTTPS=true
APP_GATEWAY_HSTS_ENABLED=true
VITE_API_BASE_URL=https://api.yourdomain.com
VITE_MANAGEMENT_BASE_URL=https://api.yourdomain.com
```

For cookie hardening in the microservices auth stack:

```text
APP_COOKIES_SECURE=true
APP_COOKIES_SAME_SITE=None
APP_COOKIES_DOMAIN=yourdomain.com
```

For same-site frontend/API deployments, `APP_COOKIES_SAME_SITE=Lax` is also valid. For cross-site frontend/API domains, browsers require `SameSite=None` together with `Secure=true`. For local HTTP-only testing, use `APP_COOKIES_SECURE=false` or login cookies will not be stored by the browser.

## 5. Verification

Before real users:

```powershell
curl https://api.yourdomain.com/actuator/health
cd frontend
npm run test:e2e
```

Also manually confirm:

- Patients cannot open doctor/admin pages.
- Doctors cannot open admin pages.
- Logged-out users are redirected to the right login page.
- Admin bootstrap is disabled after first admin access.
