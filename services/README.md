# Services

This folder is reserved for the microservices extraction of Doctor Availability Hub.

Planned services:

- `eureka-service`
- `api-gateway`
- `auth-service`
- `doctor-service`
- `patient-service`
- `availability-service`
- `notification-service`
- `admin-service`

Do not move production code here all at once. Extract one service at a time and keep the existing monolith working until the full UAT flow passes through the new service.

Recommended first extraction:

```text
auth-service
```

Reason:

- Every other service depends on login identity.
- It creates a clean security boundary.
- It forces us to solve token validation and gateway routing early.
