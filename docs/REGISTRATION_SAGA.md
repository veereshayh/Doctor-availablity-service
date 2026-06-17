# Registration Saga

Doctor and patient registration uses an orchestration-based Saga owned by `auth-service`.

## Forward flow

1. `auth-service` creates a durable `registration_saga` row with status `STARTED`.
2. It asks `doctor-service` or `patient-service` to create a profile tagged with the saga ID.
3. The saga moves to `PROFILE_CREATED`.
4. `auth-service` creates the credential record and moves the saga to `AUTH_CREATED`.
5. After the login session is issued, the saga becomes `COMPLETED`.

## Compensation flow

If credential or session creation fails:

1. Any refresh token created for the registration is deleted.
2. The new auth user is deleted.
3. The profile service receives an idempotent compensation call.
4. The profile is deleted only when its stored saga ID matches the compensation saga ID.
5. The saga becomes `COMPENSATED`.

An existing profile supplied with `doctorId` or `patientId` is linked, not created by the saga, and is never deleted
during compensation.

If a service is unavailable during compensation, the saga becomes `COMPENSATION_FAILED`. `auth-service` retries the
oldest failed compensations on the interval configured by
`APP_REGISTRATION_SAGA_COMPENSATION_RETRY_MS`.

## Internal API security

Internal profile creation and compensation calls require `X-Internal-Service-Token`. Set the same strong,
independently generated `APP_INTERNAL_SERVICE_TOKEN` value on auth, doctor, and patient services. These endpoints are
not routed by the API gateway.
