# Config Service

Target port: `8888`

Owns:

- Shared microservice configuration
- Service-specific config files
- Central place to inspect environment-level settings

Current implementation:

- `/internal/status`
- `/config/services`
- `/config/{fileName}`
- `/actuator/health`

Current config repo:

- `application.yml`
- `api-gateway.yml`
- `auth-service.yml`
- `doctor-service.yml`
- `patient-service.yml`
- `availability-service.yml`
- `notification-service.yml`
- `admin-service.yml`

This is a lightweight internal config service for the current repo. It gives us a central configuration layer now, and we can later upgrade it to a full Spring Cloud Config Server if we want remote git-backed configuration.
