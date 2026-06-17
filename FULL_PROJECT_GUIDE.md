# Doctor Availability Service: Full Project Guide

## 1. Project Overview

This application is a Spring Boot based backend system for managing:

- hospitals
- doctors
- patients
- doctor availability by date
- patient search for doctors
- alternate doctor recommendations
- patient subscriptions for doctor availability updates
- notifications
- authentication and authorization
- production-oriented security and monitoring

The core business goal is:

- a patient searches for a doctor or hospital on a particular date
- the system checks whether the doctor is available
- if unavailable, it recommends another doctor with the same specialization
- recommendation priority is:
  - same hospital
  - otherwise same city
- when admin updates doctor availability, affected patients can be notified

This document explains what was built from the beginning, how the modules fit together, and how to run and test the application.

## 2. Business Problem Solved

The application solves a real hospital/patient coordination problem.

Without such a system:

- patients do not know whether a doctor is available on a specific day
- hospitals get repeated manual calls
- alternate doctor suggestions are not systematic
- patients are not proactively informed when availability changes

With this system:

- doctor availability is stored and updated centrally
- patient search becomes dynamic and availability-aware
- alternate recommendations are automatic
- notification workflows can be triggered based on subscriptions
- auth and role separation protect doctor and patient actions

## 3. Main Modules Built

### 3.1 Hospital Module

Purpose:

- store hospital details
- connect doctors to hospitals

What it supports:

- create hospital
- update hospital
- delete hospital
- get hospital by id
- get all hospitals

### 3.2 Doctor Module

Purpose:

- store doctor information and connect each doctor to a hospital

Doctor data includes:

- doctor id
- doctor name
- specialization
- city
- hospital

What it supports:

- create doctor
- update doctor
- delete doctor
- get doctor by id
- get all doctors
- search doctor by name

### 3.3 Patient Module

Purpose:

- store patient details
- support patient-specific actions like subscriptions and notifications

What it supports:

- create patient
- update patient
- delete patient
- get patient by id
- get all patients

### 3.4 Doctor Availability Module

Purpose:

- store doctor availability by date
- let admin/doctor maintain latest doctor schedule state

Typical fields:

- doctor
- available date
- availability status
- last updated info

What it supports:

- create availability
- update availability
- delete availability
- get availability by id
- get availability by doctor/date

### 3.5 Patient Search and Recommendation Module

Purpose:

- allow patient to search doctor availability
- recommend another doctor if target doctor is unavailable

Business behavior:

- patient searches by doctor/hospital/date/specialization
- system checks target doctor availability
- if unavailable:
  - suggest same specialization doctor in same hospital
  - if none, suggest same specialization doctor in same city

What it supports:

- search by doctor/date
- search by doctor name
- recommendation generation

### 3.6 Notification Module

Purpose:

- send patient-facing messages about doctor status

Notification intent:

- doctor available message
- doctor unavailable message
- alternate doctor recommendation message

Supported direction:

- based on patient notification preference
- can be extended to email, SMS, push

### 3.7 Patient Subscription Module

Purpose:

- let patients subscribe for future doctor availability changes

Subscription data can include:

- patient
- doctor
- hospital
- specialization
- city
- date

Why this matters:

- when availability changes, the system can find affected patients automatically

### 3.8 Authentication Module

Purpose:

- secure the application with login and role separation

Implemented approach:

- Spring Security
- JWT authentication
- cookie-based auth
- refresh token flow
- session management

Roles used:

- `ADMIN`
- `DOCTER`
- `PATIENT`

### 3.9 Authorization Module

Purpose:

- make sure users can access only what they are allowed to access

Implemented behavior:

- role-based endpoint protection
- ownership-based checks for secured resources
- `403 FORBIDDEN` behavior for invalid ownership access

### 3.10 Production Security Module

Purpose:

- harden auth and request handling for production-like use

Implemented features:

- CSRF for cookie-based auth
- CORS configuration
- secure headers
- rate limiting on auth endpoints
- login failure throttling
- temporary lockout
- Redis-backed auth protection state

### 3.11 Observability Module

Purpose:

- make the service monitorable in production

Implemented features:

- Spring Boot Actuator
- Prometheus endpoint
- structured logging
- request correlation id
- health endpoint separation

## 4. Architecture Layers

The app follows a common layered backend structure.

### 4.1 Controller Layer

Responsibilities:

- expose REST APIs
- accept request payloads
- return `ResponseEntity`
- delegate work to services

### 4.2 Service Layer

Responsibilities:

- hold business logic
- validate business rules
- coordinate repository calls
- build notification/search behavior

### 4.3 Repository Layer

Responsibilities:

- database access through Spring Data JPA
- CRUD operations
- custom finder methods

### 4.4 DTO Layer

Responsibilities:

- clean request/response payload models
- validation annotations
- avoid exposing entity internals directly

### 4.5 Entity Layer

Responsibilities:

- JPA persistence models
- relationships between hospital, doctor, patient, availability, auth user, subscription

## 5. Important Entity Relationships Added

The project was improved to use relational mapping where needed.

Examples:

- hospital to doctors: one-to-many
- doctor to hospital: many-to-one
- doctor to availability records: one-to-many
- patient to subscriptions: one-to-many
- auth user to doctor or patient linkage depending on role

Why this matters:

- avoids flat disconnected records
- makes ownership checks easier
- improves future query design

## 6. Validation Work Done

Validation was added across DTOs and entity-facing request models.

Examples of validations:

- `@NotNull`
- `@NotBlank`
- `@Size`
- `@Pattern`
- request body validation with `@Valid`

This helps:

- reject invalid data early
- keep database cleaner
- return clearer Postman errors

## 7. Error Handling Improvements

A consistent JSON error response shape was added.

Typical error response fields:

- timestamp
- status
- error
- message
- path
- optional validation errors

Handled scenarios include:

- validation failures
- access denied
- authentication errors
- resource not found
- method errors
- generic API exceptions

This makes Postman testing easier and more predictable.

## 8. Search and Recommendation Logic

This is one of the core business features.

### 8.1 Patient Search Flow

1. Patient searches doctor or hospital for a date
2. System checks target doctor availability
3. If doctor is available:
   - return available result
4. If doctor is unavailable:
   - search same specialization doctor in same hospital
5. If still not found:
   - search same specialization doctor in same city
6. Return recommendation result

### 8.2 Doctor Name Search

This was added because real users usually search doctors by name first.

Supported behavior:

- patient can search doctor by doctor name
- results can then be used for availability checks

## 9. Notification and Subscription Flow

### 9.1 Notification Flow

1. Patient is associated with a notification preference
2. Search result is converted into a user-facing message
3. Message can indicate:
   - doctor available
   - doctor unavailable
   - alternate doctor recommended

### 9.2 Subscription Flow

1. Patient subscribes for a doctor/hospital/specialization/date
2. Admin updates doctor availability
3. System finds matching subscriptions
4. System sends notifications automatically

This is how the app moves from passive checking to proactive updates.

## 10. Authentication and Security Work Done

This was built in multiple steps.

### 10.1 JWT Auth

Implemented:

- register
- login
- access token
- refresh token
- logout
- logout all
- active sessions
- revoke session

### 10.2 Cookie-Based Auth

Implemented:

- auth token cookie
- refresh token cookie
- secure cookie handling

Why:

- useful for browser-based frontend
- cleaner than manually storing bearer tokens in frontend code

### 10.3 Spring Security Role Protection

Protected by roles:

- doctor endpoints
- patient endpoints
- admin/actuator endpoints

### 10.4 Ownership Authorization

Implemented checks so users can only access resources they own where applicable.

This helps prevent:

- patient accessing another patient data
- doctor updating another doctor data

### 10.5 CSRF Protection

Because auth uses cookies, CSRF protection was added.

Important behavior:

- client calls `GET /auth/csrf`
- response sets `XSRF-TOKEN` cookie
- client sends `X-XSRF-TOKEN` header for state-changing requests

Observed local behavior during testing:

- login succeeds when the CSRF cookie is sent
- and the header matches the token expected by the server flow

### 10.6 CORS

Added configurable CORS so browser frontend can call backend safely.

Prod property:

- `CORS_ALLOWED_ORIGINS`

### 10.7 Secure Headers

Security headers were configured to improve browser-side safety.

### 10.8 Rate Limiting and Lockout

Implemented for:

- `/auth/login`
- `/auth/register`
- `/auth/refresh`

Behavior:

- too many requests are throttled
- repeated failed logins temporarily lock the username/IP combination

### 10.9 Redis-Backed Auth Protection

This was an important production-grade improvement.

Why Redis:

- in-memory lockout works only for one app instance
- Redis shares lockout/rate-limit state across multiple instances

Result:

- lockout state survives across app instances
- distributed deployments behave consistently

## 11. Monitoring and Production Readiness Work

### 11.1 Actuator

Configured endpoints:

- `/actuator/health`
- `/actuator/info`
- `/actuator/metrics`
- `/actuator/prometheus`

Security behavior:

- health/info can be public
- Prometheus and other management endpoints require admin access

### 11.2 Prometheus Metrics

Auth-related counters were exposed, including security event counters.

Example:

- `auth_security_events_total`

### 11.3 Structured Logging

Logs were improved to include:

- stable log format
- request id
- better operational tracing

### 11.4 Request Correlation

Correlation id support was added so logs can be tied to a single request flow.

## 12. Database and Migration Work

### 12.1 Flyway

Flyway migrations were added so schema evolution is controlled.

Why it matters:

- production should not depend on `ddl-auto=update`
- schema changes must be explicit and repeatable

### 12.2 Role Column Support

A migration/fix was added for `ADMIN` support in `auth_user.role`, especially for older schema variants.

### 12.3 Indexing Direction

Indexes and migration improvements were added for:

- filter paths
- sort paths
- refresh token access patterns

## 13. Production-Like Local Setup

The project was tested in a production-like local mode with:

- MySQL
- Redis
- SSL
- Actuator on separate management port
- prod profile

Typical ports used:

- app: `8080`
- management: `9090`
- Redis: `6379`

## 14. Files Added for Running and Ops

Important support files created/updated:

- `README.md`
- `PROD_RUNBOOK.md`
- `POSTMAN_STRICT_RUN_ORDER.md`
- `FULL_PROJECT_GUIDE.md`
- Postman collection
- local prod scripts
- Redis smoke scripts
- environment example file

## 15. Key Testing Milestones Completed

### 15.1 Functional Testing

Verified:

- hospital flows
- doctor flows
- patient flows
- availability flows
- search flows
- recommendation behavior
- auth APIs
- notification/subscription related flows

### 15.2 Security Testing

Verified:

- login/register/refresh routing
- cookie-based auth
- CSRF flow
- forbidden access behavior
- role-based endpoint protection
- ownership-based access denial

### 15.3 Production-Like Testing

Verified:

- app runs in `prod` profile
- SSL endpoints work
- actuator health works
- actuator Prometheus works after admin login
- Redis-backed auth lockout works

### 15.4 Multi-Instance Redis Verification

This was one of the most important validations.

What was done:

1. Started app instance 1 on `8080/9090`
2. Started app instance 2 on `8081/9091`
3. Triggered repeated failed login on instance 1
4. Username got locked
5. Tried same username on instance 2
6. Instance 2 immediately returned `429`

Meaning:

- Redis lockout state is truly shared across instances

After verification:

- extra instance was stopped
- main instance was left running

## 16. Problems Faced and How They Were Solved

### 16.1 Windows Maven `.m2` Permission / Access Problems

Problem:

- Maven could not write cleanly to the global cache or target paths in some runs

Approach:

- used project/local temporary Maven repo paths
- avoided global `.m2` dependency failures

### 16.2 `target/test-classes` Lock Issue

Problem:

- Windows file locks blocked `testResources`

Approach:

- used runtime startup with test lifecycle skipped
- adjusted prod scripts to avoid that blocker

### 16.3 Missing Auth Store Bean

Problem:

- app failed in prod because `AuthProtectionStore` bean was not available

Fix:

- added explicit `AuthProtectionStoreConfig`
- made Redis/in-memory store selection explicit

### 16.4 Missing `ObjectMapper`

Problem:

- auth rate limit filter needed `ObjectMapper`

Fix:

- added JSON support and explicit Jackson config

### 16.5 Cross-Instance Startup Issues

Problem:

- passing both ports in one run argument was parsed incorrectly

Fix:

- used environment `PORT=8081`
- passed management port separately

## 17. How to Run the App Now

### 17.1 Prerequisites

You need:

- Java 17
- Maven wrapper
- MySQL running
- Redis running

### 17.2 Main App Run

Run the main prod-like app using the existing script:

```powershell
E:\users\doctor-availability-service\docteravailabiltystatus\scripts\run-prod-local.ps1
```

Important environment values:

- `SPRING_PROFILES_ACTIVE=prod`
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `SSL_KEYSTORE_PATH`
- `SSL_KEYSTORE_PASSWORD`
- `SSL_KEY_ALIAS`

### 17.3 Redis

Make sure Redis is running on:

```text
localhost:6379
```

## 18. How to Test the App from Beginning

Recommended order:

1. Create hospital
2. Create doctor
3. Create patient
4. Register auth users
5. Login
6. Create availability
7. Search doctor availability
8. Search doctor by name
9. Create subscription
10. Test notification flow
11. Test refresh/session/logout APIs

## 19. Security Testing Order

### 19.1 CSRF + Login

1. Call:

```http
GET /auth/csrf
```

2. Then call:

```http
POST /auth/login
```

3. Send:

- CSRF cookie
- `X-XSRF-TOKEN` header

### 19.2 Admin Monitoring Access

1. Login as admin
2. Call:

```http
GET /actuator/prometheus
```

3. Expect admin-only success

## 20. Postman Notes

When using self-signed SSL locally:

- disable SSL certificate verification in Postman

For state-changing APIs:

- call `/auth/csrf` first
- then send CSRF token header and cookie

## 21. Current Verified Status

At the current point, the project is in a strong local production-like state.

Verified good:

- single app instance running
- Redis running
- health endpoint working
- login working
- Prometheus working
- auth lockout working
- Redis sharing across instances verified

## 22. What Still Counts as Future Hardening

The project is solid, but a fully enterprise production rollout can still add:

- real secret manager integration
- API gateway
- WAF
- backup/restore automation
- container orchestration
- dashboarding
- alerting
- distributed tracing
- deployment pipeline

These are next-level production operations, not core application correctness gaps.

## 23. Suggested Final Understanding

You now have a backend that covers:

- domain modeling
- CRUD
- availability tracking
- patient search
- doctor recommendation
- patient subscription
- notification direction
- auth
- role security
- CSRF
- cookie auth
- refresh flow
- lockout
- Redis shared security state
- actuator
- Prometheus
- structured logs
- prod-like local validation

That means the app is no longer just a classroom CRUD project. It behaves much more like a real backend system with business logic, security, and operational readiness.

## 24. Best Next Steps From Here

If continuing later, best next items are:

1. Build or connect a frontend UI
2. Add real email/SMS provider integration
3. Add API gateway if moving to multi-service architecture
4. Add CI/CD pipeline
5. Deploy to a staging environment
6. Add dashboards and alerts

