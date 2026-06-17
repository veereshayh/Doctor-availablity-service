# Controlled Resilience4j Retries

Retries are limited to read-only, idempotent service calls.

## Policy

- Maximum attempts: 3, including the original call.
- Initial delay: 250 milliseconds.
- Backoff: exponential, multiplier 2.
- Retried failures: network errors, timeouts, HTTP 429, and HTTP 5xx.
- Immediate failures: HTTP 400, 401, 403, 404, validation errors, and business-rule errors.

## Retried operations

- Gateway GET, HEAD, and OPTIONS proxy requests.
- Patient doctor, hospital, specialization, city, availability, and photo lookups.
- Availability-service doctor and hospital lookups.
- Notification-service patient contact lookup.
- Admin dashboard statistics, lists, profile details, and certificate downloads.

## Operations intentionally not retried

- Doctor or patient registration/profile creation.
- Saga compensation calls.
- Appointment booking.
- Availability, schedule, and profile updates.
- Doctor approval or rejection.
- Notification publishing or external email/SMS/push delivery.

Write operations remain single-attempt because retrying them without a dedicated
idempotency key could create duplicate or conflicting data.
