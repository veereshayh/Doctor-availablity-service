# Doctor Availability Service
## PDF-Ready Technical Documentation

### 1. Introduction

This document is a formal project explanation for the **Doctor Availability Service** application.

It is written in a PDF-ready structure so it can be:

- kept as project documentation
- converted into PDF
- used for viva, interview, project handover, or final submission

This guide explains:

- the project purpose
- package structure
- every important class
- important methods in each class
- how the modules work together
- the security flow
- the production-readiness work completed

---

## 2. Project Objective

The objective of this application is to manage doctor availability and help patients find the right doctor on the right date.

The system supports the following business flow:

1. A patient searches for a doctor or hospital for a particular date.
2. The system checks whether the doctor is available on that date.
3. If the doctor is unavailable, the system recommends:
   - another doctor with the same specialization in the same hospital
   - or another doctor in the same city with the same specialization
4. Patients can subscribe to doctor or availability updates.
5. When admin updates the doctor availability, the system can notify subscribed patients.

This converts manual hospital coordination into an automated backend service.

---

## 3. Technology Stack

### Backend

- Java 17
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- Spring Security
- Hibernate Validator

### Database and Storage

- MySQL
- Redis

### Security

- JWT
- Cookie-based authentication
- Refresh tokens
- CSRF protection
- Role-based authorization
- Ownership authorization

### Production and Monitoring

- Spring Boot Actuator
- Prometheus metrics
- Structured logging
- Request correlation id
- Flyway migrations

---

## 4. Package Structure

The application is organized into the following main packages:

- `bootstrap`
- `config`
- `Controller`
- `dto`
- `exception`
- `logging`
- `mapper`
- `model`
- `repo`
- `security`
- `security.store`
- `service`
- `serviceimpl`
- `util`

Each package has a clear purpose.

---

## 5. Application Entry Point

### Class: `DocteravailabiltystatusApplication`

Purpose:

- main Spring Boot startup class
- launches the entire application context

Why it matters:

- this is the first class executed when the application starts
- it enables Spring Boot auto-configuration and component scanning

---

## 6. Bootstrap Package

The bootstrap package contains classes that prepare initial system state at startup.

### Class: `AdminBootstrapLoader`

Purpose:

- older admin creation bootstrap class
- ensures an admin account can be created automatically at startup if required

### Important Methods

#### `AdminBootstrapLoader(...)`

Purpose:

- constructor injection for dependencies like `AuthUserRepository` and `PasswordEncoder`

#### `run(String... args)`

Purpose:

- executes at application startup
- checks whether admin bootstrap is needed
- creates the admin user when appropriate

### Class: `AdminBootstrapRunner`

Purpose:

- improved admin bootstrap runner
- responsible for one-time admin initialization in production-like environments

### Important Methods

#### `run(String... args)`

Purpose:

- executes at startup
- reads bootstrap-related configuration
- creates an `ADMIN` user if enabled and not already present

### Class: `AuthUserRoleColumnFixerRunner`

Purpose:

- helps older schemas support the `ADMIN` role correctly

### Important Methods

#### `run(String... args)`

Purpose:

- runs at startup
- checks database column compatibility
- prevents failures when older schemas do not support newer role values

### Class: `BootstrapDataLoader`

Purpose:

- inserts sample data when bootstrap data loading is enabled

Typical seeded data:

- hospitals
- doctors
- patients

### Important Methods

#### `BootstrapDataLoader(...)`

Purpose:

- injects repositories needed for seeding data

#### `run(String... args)`

Purpose:

- executes at startup
- inserts bootstrap data if enabled

---

## 7. Config Package

### Class: `JacksonConfig`

Purpose:

- provides the `ObjectMapper` bean explicitly

### Important Methods

#### `objectMapper()`

Purpose:

- creates and returns a configured Jackson `ObjectMapper`
- registers standard modules automatically

---

## 8. Controller Package

Controllers expose REST endpoints and connect HTTP requests to service-layer logic.

### Class: `AuthController`

Purpose:

- handles registration, login, refresh, logout, session management, and CSRF bootstrap

### Important Methods

#### `register(...)`

Purpose:

- registers a new auth user
- creates auth session
- writes access and refresh cookies

#### `csrf(CsrfToken csrfToken)`

Purpose:

- returns CSRF token information
- helps browser or Postman clients bootstrap cookie-based CSRF protection

#### `login(...)`

Purpose:

- authenticates a user
- generates session tokens
- writes auth and refresh cookies

#### `refresh(...)`

Purpose:

- reads refresh token from cookie
- creates a new access token and rotated refresh token session

#### `logout(...)`

Purpose:

- invalidates current refresh token
- clears auth cookies

#### `getSessions(...)`

Purpose:

- returns the active sessions for the logged-in user

#### `revokeSession(...)`

Purpose:

- revokes a specific session by id

#### `logoutAll(...)`

Purpose:

- revokes all sessions for the current user
- clears cookies

### Class: `HospitalController`

Purpose:

- exposes hospital APIs

### Important Methods

#### `findAllHospital(...)`

Purpose:

- returns paginated hospital list
- supports filter values like city and hospital name

#### `addTheHospital(...)`

Purpose:

- creates a new hospital

#### `findHospitalById(...)`

Purpose:

- fetches one hospital by id

#### `updateHospital(...)`

Purpose:

- updates an existing hospital

#### `deleteHospital(...)`

Purpose:

- deletes a hospital by id

### Class: `DocterController`

Purpose:

- exposes doctor APIs

### Important Methods

#### `findAllDocters(...)`

Purpose:

- returns paginated doctor data
- supports filter values like specialization, city, and hospital

#### `addTheDocter(...)`

Purpose:

- creates a new doctor record

#### `findDocterById(...)`

Purpose:

- fetches one doctor by id

#### `updateDocter(...)`

Purpose:

- updates doctor information

#### `deleteDocter(...)`

Purpose:

- deletes a doctor record

### Class: `PatientController`

Purpose:

- exposes patient CRUD APIs

### Important Methods

#### `findAllPatients(...)`

Purpose:

- returns paginated patient data
- supports filters like city and preferred notification type

#### `addPatient(...)`

Purpose:

- creates a patient record

#### `findPatientById(...)`

Purpose:

- fetches patient by id

#### `updatePatient(...)`

Purpose:

- updates patient details

#### `deletePatient(...)`

Purpose:

- deletes patient record

### Class: `DocterAvailabilityController`

Purpose:

- exposes APIs for doctor availability management

### Important Methods

#### `findAllDocterAvailability(...)`

Purpose:

- returns paginated availability records
- supports filters by date and status

#### `addDocterAvailability(...)`

Purpose:

- creates an availability entry for a doctor

#### `findDocterAvailabilityById(...)`

Purpose:

- fetches availability record by id

#### `findDocterAvailabilityByDocterId(...)`

Purpose:

- fetches availability records by doctor id
- supports date and status filtering

#### `updateDocterAvailability(...)`

Purpose:

- updates a doctor’s availability entry
- can trigger automatic notification logic

#### `deleteDocterAvailability(...)`

Purpose:

- deletes an availability entry

### Class: `PatientSearchController`

Purpose:

- exposes patient-facing search endpoints

### Important Methods

#### `searchDocterAvailability(...)`

Purpose:

- searches whether a doctor is available on a requested date
- returns recommendation details if unavailable

#### `searchDoctersByName(...)`

Purpose:

- lets users search doctors by name
- supports a more realistic patient search behavior

### Class: `PatientSubscriptionController`

Purpose:

- handles patient subscriptions for future doctor availability updates

### Important Methods

#### `findAllSubscriptions(...)`

Purpose:

- returns paginated subscription records
- supports active and date filtering

#### `addSubscription(...)`

Purpose:

- creates a new patient subscription

#### `findSubscriptionById(...)`

Purpose:

- fetches subscription by id

#### `findSubscriptionsByPatientId(...)`

Purpose:

- fetches subscriptions belonging to one patient

#### `updateSubscription(...)`

Purpose:

- updates a patient subscription

#### `deleteSubscription(...)`

Purpose:

- deletes subscription record

### Class: `NotificationController`

Purpose:

- exposes notification APIs and notification log lookup

### Important Methods

#### `sendAvailabilityNotification(...)`

Purpose:

- manually triggers a notification flow for a patient based on doctor availability or search result

#### `findAllNotifications(...)`

Purpose:

- returns paginated notification logs

#### `findNotificationsByPatientId(...)`

Purpose:

- returns notification logs for one patient

---

## 9. DTO Package

DTO classes define request and response payloads.

They are important because:

- they protect internal entities from direct exposure
- they provide validation
- they keep API payloads structured and clean

### Authentication DTOs

- `AuthClientMetaDto`: carries IP address and user agent
- `AuthLoginRequest`: login request with username and password
- `AuthRegisterRequest`: registration request with username, password, role, and linked entity id
- `AuthResponse`: auth success response body
- `AuthSessionDto`: internal auth/session transport object
- `RefreshSessionDto`: refresh-token session view

### Domain DTOs

- `HospitalRequestDto`: request payload for hospital create/update
- `HospitalResponseDto`: hospital response payload
- `DocterRequestDto`: request payload for doctor create/update
- `DocterResponseDto`: doctor response payload
- `PatientRequestDto`: request payload for patient create/update
- `PatientResponseDto`: patient response payload
- `DocterAvailabilityRequestDto`: request payload for availability create/update
- `DocterAvailabilityResponseDto`: availability response payload
- `PatientSubscriptionRequestDto`: subscription request payload
- `PatientSubscriptionResponseDto`: subscription response payload
- `PatientSearchResponse`: search result showing availability or alternate recommendation
- `DocterRecommendationDto`: recommended doctor details
- `NotificationRequest`: request payload to build/send notification
- `NotificationResponse`: notification result payload
- `NotificationLogResponseDto`: notification log response payload
- `PagedResponseDto<T>`: standard paginated API response wrapper

---

## 10. Exception Package

### Record: `ApiErrorResponse`

Purpose:

- standard structure for API error responses

Fields include:

- timestamp
- status
- error
- message
- path
- validation error details

### Class: `GlobalExceptionHandler`

Purpose:

- central exception handling for the full API

What it handles:

- validation failures
- authentication errors
- access denied errors
- not found errors
- response status exceptions
- endpoint not found situations

---

## 11. Logging Package

### Class: `RequestCorrelationFilter`

Purpose:

- adds a request correlation id to each incoming request

Why it matters:

- allows log tracing for one request path
- improves debugging and production diagnostics

---

## 12. Mapper Package

### Class: `ApiMapper`

Purpose:

- converts between entities and DTOs

Why it matters:

- keeps controller and service classes cleaner
- centralizes mapping logic

---

## 13. Model Package

The model package contains JPA entities.

### Class: `Hospital`

Purpose:

- stores hospital information
- acts as parent for doctor association

### Class: `Docter`

Purpose:

- stores doctor details such as doctor name, specialization, city, and hospital

### Class: `Patient`

Purpose:

- stores patient details like city and preferred notification type

### Class: `DocterAvailability`

Purpose:

- stores doctor availability by date and status
- central to the core business flow

### Class: `PatientSubscription`

Purpose:

- stores what a patient wants to be notified about

### Class: `NotificationLog`

Purpose:

- stores sent notification history for audit and review

### Class: `AuthUser`

Purpose:

- stores login user information such as username, password, role, and linked doctor or patient identity

### Class: `RefreshToken`

Purpose:

- stores refresh token sessions
- supports logout, refresh, logout-all, and revoke-session features

### Enum: `UserRole`

Purpose:

- defines `ADMIN`, `DOCTER`, and `PATIENT`

---

## 14. Repository Package

Repositories handle database access.

- `HospitalRepository`: hospital CRUD and search
- `DocterRepository`: doctor CRUD and search
- `PatientRepository`: patient CRUD and lookup
- `DocterAvailabilityRepository`: availability lookup by doctor, date, and status
- `PatientSubscriptionRepository`: subscription lookup by patient and date
- `NotificationLogRepository`: notification log storage and filtering
- `AuthUserRepository`: auth user lookup by username and linked identity
- `RefreshTokenRepository`: refresh session storage and revocation support

---

## 15. Service Interfaces

Service interfaces define the business contract.

### Interface: `Hospitalservice`

Methods:

- `findAllHospitals(...)`
- `addNewHospital(...)`
- `findHospitalById(...)`
- `updateHospital(...)`
- `deleteHospital(...)`

### Interface: `Docterservice`

Methods:

- `findAllDocters(...)`
- `addNewDocter(...)`
- `findDocterById(...)`
- `updateDocter(...)`
- `deleteDocter(...)`

### Interface: `PatientService`

Methods:

- `findAllPatients(...)`
- `addNewPatient(...)`
- `findPatientById(...)`
- `updatePatient(...)`
- `deletePatient(...)`

### Interface: `DocterAvailabilityService`

Methods:

- `findAllDocterAvailability(...)`
- `addDocterAvailability(...)`
- `findDocterAvailabilityById(...)`
- `findDocterAvailabilityByDocterId(...)`
- `updateDocterAvailability(...)`
- `deleteDocterAvailability(...)`

### Interface: `PatientSearchService`

Methods:

- `searchDocterAvailability(...)`
- `searchDoctersByName(...)`

### Interface: `NotificationService`

Methods:

- `sendAvailabilityNotification(...)`
- `sendAutomaticNotificationsForAvailability(...)`
- `findAllNotifications(...)`
- `findNotificationsByPatientId(...)`

### Interface: `PatientSubscriptionService`

Methods:

- `findAllSubscriptions(...)`
- `addSubscription(...)`
- `findSubscriptionById(...)`
- `findSubscriptionsByPatientId(...)`
- `findActiveSubscriptionsByDate(...)`
- `updateSubscription(...)`
- `deleteSubscription(...)`

### Interface: `AuthService`

Methods:

- `register(...)`
- `login(...)`
- `refresh(...)`
- `logout(...)`
- `logoutAll(...)`
- `getActiveSessions(...)`
- `revokeSession(...)`

---

## 16. Service Implementation Package

This is where the main business logic lives.

### Class: `HospitalServiceImpl`

Important methods:

- `findAllHospitals(...)`: paginated hospital search
- `addNewHospital(...)`: creates hospital
- `findHospitalById(...)`: loads hospital or throws not found
- `updateHospital(...)`: updates existing hospital
- `deleteHospital(...)`: deletes hospital

### Class: `DocterServiceImpl`

Important methods:

- `findAllDocters(...)`: paginated filtered doctor list
- `addNewDocter(...)`: creates doctor and links hospital
- `findDocterById(...)`: fetches doctor
- `updateDocter(...)`: updates doctor details
- `deleteDocter(...)`: deletes doctor

### Class: `PatientServiceImpl`

Important methods:

- `findAllPatients(...)`: paginated filtered patient list
- `addNewPatient(...)`: creates patient
- `findPatientById(...)`: loads patient by id
- `updatePatient(...)`: updates patient
- `deletePatient(...)`: deletes patient

### Class: `DocterAvailabilityServiceImpl`

Important methods:

- `findAllDocterAvailability(...)`: paginated availability search
- `addDocterAvailability(...)`: creates availability
- `findDocterAvailabilityById(...)`: loads one availability record
- `findDocterAvailabilityByDocterId(...)`: gets availability by doctor
- `updateDocterAvailability(...)`: updates availability and can trigger notification logic
- `deleteDocterAvailability(...)`: deletes availability record

### Class: `PatientSearchServiceImpl`

Important methods:

- `searchDocterAvailability(...)`: checks availability and recommends alternate doctors
- `searchDoctersByName(...)`: searches doctors by doctor name

Recommendation rule:

- same specialization in same hospital
- otherwise same specialization in same city

### Class: `PatientSubscriptionServiceImpl`

Important methods:

- `findAllSubscriptions(...)`: paginated subscription search
- `addSubscription(...)`: creates subscription
- `findSubscriptionById(...)`: fetches subscription
- `findSubscriptionsByPatientId(...)`: loads subscriptions for a patient
- `findActiveSubscriptionsByDate(...)`: important helper for automatic notifications
- `updateSubscription(...)`: updates subscription
- `deleteSubscription(...)`: deletes subscription

### Class: `NotificationServiceImpl`

Important methods:

- `sendAvailabilityNotification(...)`: creates and logs patient notification
- `sendAutomaticNotificationsForAvailability(...)`: finds matching subscriptions and sends notifications when availability changes
- `findAllNotifications(...)`: paginated notification log retrieval
- `findNotificationsByPatientId(...)`: patient-specific notification log retrieval

### Class: `AuthServiceImpl`

Important methods:

- `register(...)`: creates auth user and session
- `login(...)`: authenticates user, checks lockout, creates tokens, writes session data
- `refresh(...)`: validates refresh token and rotates session
- `logout(...)`: revokes one refresh-token session
- `logoutAll(...)`: revokes all sessions for a user
- `getActiveSessions(...)`: lists sessions
- `revokeSession(...)`: revokes one selected session

---

## 17. Security Package

This package provides all application security features.

### Class: `SecurityConfig`

Purpose:

- central Spring Security configuration

Important methods:

- `securityFilterChain(HttpSecurity http)`: configures endpoint authorization, CSRF, CORS, filters, and Actuator protection
- `corsConfigurationSource()`: defines allowed origins, headers, and methods
- `authenticationProvider()`: creates DAO-based auth provider
- `passwordEncoder()`: provides BCrypt password encoder
- `authenticationManager(...)`: exposes authentication manager

### Class: `JwtService`

Purpose:

- creates and validates JWT tokens

Important methods:

- `generateAccessToken(...)`
- `generateRefreshToken(...)`
- `extractUsername(...)`
- `isTokenValid(...)`
- `isAccessTokenValid(...)`
- `isRefreshToken(...)`
- `isTokenExpired(...)`
- `extractExpiration(...)`
- `extractTokenType(...)`
- `isParsable(...)`

### Class: `JwtAuthenticationFilter`

Purpose:

- reads JWT from cookie
- validates it
- sets Spring Security context

### Class: `CustomUserDetailsService`

Purpose:

- loads `AuthUser` by username for Spring Security

Important method:

- `loadUserByUsername(String username)`

### Class: `AuthCookieService`

Purpose:

- manages auth and refresh cookies

Important methods:

- `addAuthCookie(...)`
- `clearAuthCookie(...)`
- `addRefreshCookie(...)`
- `clearRefreshCookie(...)`
- `extractTokenFromCookies(...)`
- `extractRefreshTokenFromCookies(...)`

### Class: `AuthRateLimitFilter`

Purpose:

- intercepts auth endpoints
- applies rate limiting before request processing

Protected endpoints:

- `/auth/login`
- `/auth/register`
- `/auth/refresh`

### Class: `AuthSecurityService`

Purpose:

- handles auth rate-limiting and temporary lockout logic

Important methods:

- `tryConsumeRateLimit(...)`
- `assertLoginNotLocked(...)`
- `getRemainingLockSeconds(...)`
- `recordLoginFailure(...)`
- `recordLoginSuccess(...)`

### Record: `RateLimitDecision`

Purpose:

- returns:
  - whether request is allowed
  - retry time
  - limit description

### Class: `AuthAuditService`

Purpose:

- records auth-related events in logs and metrics

Important methods:

- `logRateLimited(...)`
- `logLoginFailed(...)`
- `logLoginLocked(...)`
- `logLoginSucceeded(...)`

### Class: `OwnershipAuthorizationService`

Purpose:

- enforces that patient or doctor users can only operate on their own records

Important methods:

- `getCurrentAuthUser()`
- `requireCurrentUserPatientId()`
- `requireCurrentUserDocterId()`
- `requirePatientOwnership(Long patientId)`
- `requireDocterOwnership(Long docterId)`

---

## 18. Security Store Package

This package supports distributed auth protection.

### Interface: `AuthProtectionStore`

Purpose:

- abstraction for rate-limit and lockout state storage

Methods:

- increment rate limit counter
- get lock status
- increment failure count
- set lock state
- clear failure state

### Record: `WindowCounterState`

Purpose:

- stores counter value and TTL

### Class: `InMemoryAuthProtectionStore`

Purpose:

- fallback store for single-instance or Redis-unavailable mode

### Class: `RedisAuthProtectionStore`

Purpose:

- Redis-backed implementation for multi-instance shared state

### Class: `AuthProtectionStoreConfig`

Purpose:

- selects Redis-backed store when available
- falls back to in-memory store otherwise

---

## 19. Util Package

### Class: `PaginationUtils`

Purpose:

- helper for pagination defaults and page parameters

---

## 20. Main Business Flow

### Patient Search Flow

1. Patient calls search endpoint.
2. `PatientSearchController` receives request.
3. `PatientSearchServiceImpl` checks doctor availability.
4. If doctor is available, available result is returned.
5. If doctor is unavailable:
   - search same specialization in same hospital
   - otherwise search same specialization in same city
6. `PatientSearchResponse` is returned.

### Availability Update to Notification Flow

1. Admin or doctor updates availability.
2. `DocterAvailabilityServiceImpl` updates the record.
3. `NotificationServiceImpl.sendAutomaticNotificationsForAvailability(...)` is triggered.
4. Matching subscriptions are found.
5. Notification messages are created and logged.

---

## 21. Security Flow

### Login Flow

1. Client calls `GET /auth/csrf`
2. Server returns CSRF token and cookie
3. Client calls `POST /auth/login`
4. CSRF is validated
5. Rate limiting is checked
6. `AuthServiceImpl.login(...)` authenticates the user
7. Access and refresh tokens are created
8. Cookies are written

### Protected API Flow

1. Client sends auth cookie
2. `JwtAuthenticationFilter` validates JWT
3. Security context is set
4. Role and ownership rules are applied
5. Controller executes business logic

---

## 22. Production-Readiness Work Completed

The following production-oriented improvements were completed:

- DTO validation
- global error response structure
- JWT authentication
- cookie-based authentication
- refresh token rotation
- logout and logout-all
- ownership authorization
- CSRF
- CORS
- secure headers
- auth rate limiting
- login lockout
- Redis-backed distributed auth protection
- Actuator health and Prometheus
- structured logging
- request correlation id
- Flyway migration support

---

## 23. Verified Runtime Status

The application has already been verified in a production-like local setup.

Verified successfully:

- app running on `8080/9090`
- Redis running on `6379`
- health endpoint returns `200`
- admin login returns `200`
- Prometheus returns `200` after admin login
- auth lockout returns `429` after repeated failed attempts
- Redis shared lockout worked across two instances

This means the project is not just CRUD-only. It behaves like a serious backend system.

---

## 24. How to Export This File to PDF

### Option 1: VS Code

1. Open this Markdown file
2. Open Markdown preview
3. Print to PDF

### Option 2: Typora

1. Open file
2. Select export
3. Export as PDF

### Option 3: Word

1. Open the Markdown in a Markdown editor
2. Copy content into Word
3. Save as PDF

---

## 25. Final Conclusion

This project is a full backend system for doctor availability management and patient coordination.

It includes:

- modular domain design
- REST API structure
- validation
- recommendation logic
- subscription workflow
- notification workflow
- JWT security
- cookie auth
- CSRF
- Redis-backed lockout
- multi-instance auth protection
- Actuator and Prometheus monitoring

From a project perspective, this is now a strong backend application with both business depth and production-oriented architecture.

