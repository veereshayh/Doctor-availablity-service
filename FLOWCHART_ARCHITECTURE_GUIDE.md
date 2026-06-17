# Doctor Availability Service
## Flowchart And Architecture Diagram Guide

## 1. Purpose

This document gives a visual explanation of the project using:

- architecture diagram
- patient search flowchart
- doctor availability update flowchart
- authentication flowchart
- notification and subscription flowchart
- production deployment view

This file is useful for:

- project presentation
- viva
- PDF export
- architecture explanation

---

## 2. High-Level Architecture

```mermaid
flowchart LR
    A["Patient / Doctor / Admin Client"] --> B["Spring Boot REST Controllers"]
    B --> C["Service Layer"]
    C --> D["Repository Layer"]
    D --> E["MySQL Database"]

    B --> F["Security Layer"]
    F --> G["JWT + Cookies + CSRF"]

    C --> H["Notification Module"]
    C --> I["Patient Search Module"]
    C --> J["Subscription Module"]

    F --> K["Redis Auth Protection Store"]
    B --> L["Actuator / Prometheus"]
```

### Explanation

- clients call REST APIs
- controllers receive requests
- services contain business logic
- repositories access MySQL
- security layer validates authentication and authorization
- Redis stores distributed rate-limit and lockout state
- Actuator and Prometheus expose operational metrics

---

## 3. Layered Architecture

```mermaid
flowchart TB
    A["Client Layer"] --> B["Controller Layer"]
    B --> C["DTO Layer"]
    B --> D["Service Layer"]
    D --> E["Mapper Layer"]
    D --> F["Repository Layer"]
    F --> G["Entity / Model Layer"]
    F --> H["MySQL"]
    D --> I["Security Components"]
    I --> J["Redis"]
    D --> K["Notification Logic"]
```

### Explanation

- controller layer handles HTTP requests and responses
- DTO layer shapes API payloads
- service layer holds all main business rules
- mapper layer converts between entity and DTO
- repository layer talks to database
- security components protect access and auth flow

---

## 4. Main Module Architecture

```mermaid
flowchart TB
    A["Hospital Module"]
    B["Doctor Module"]
    C["Patient Module"]
    D["Doctor Availability Module"]
    E["Patient Search Module"]
    F["Subscription Module"]
    G["Notification Module"]
    H["Authentication Module"]
    I["Monitoring Module"]

    A --> B
    B --> D
    C --> E
    C --> F
    D --> E
    D --> G
    F --> G
    H --> A
    H --> B
    H --> C
    I --> H
```

### Explanation

- hospitals contain doctors
- doctors have availability records
- patients search doctors and create subscriptions
- subscriptions and availability updates trigger notifications
- authentication protects all modules
- monitoring observes runtime behavior

---

## 5. Patient Search Flowchart

```mermaid
flowchart TD
    A["Patient Searches Doctor / Hospital / Date"] --> B["PatientSearchController"]
    B --> C["PatientSearchServiceImpl"]
    C --> D["Check Doctor Availability"]
    D --> E{"Doctor Available?"}
    E -- Yes --> F["Return Available Result"]
    E -- No --> G["Find Same Specialization Doctor In Same Hospital"]
    G --> H{"Found?"}
    H -- Yes --> I["Return Recommended Doctor"]
    H -- No --> J["Find Same Specialization Doctor In Same City"]
    J --> K{"Found?"}
    K -- Yes --> L["Return City-Level Recommendation"]
    K -- No --> M["Return Not Available / No Recommendation"]
```

### Explanation

This is the main business flow of the application.

- first preference is exact doctor availability
- second preference is same specialization in same hospital
- third preference is same specialization in same city

---

## 6. Doctor Name Search Flowchart

```mermaid
flowchart TD
    A["Patient Enters Doctor Name"] --> B["PatientSearchController.searchDoctersByName"]
    B --> C["PatientSearchServiceImpl.searchDoctersByName"]
    C --> D["DocterRepository Search By Name"]
    D --> E["Return Matching Doctor List"]
```

### Explanation

This supports real-world usage because many patients search by doctor name first.

---

## 7. Doctor Availability Update Flowchart

```mermaid
flowchart TD
    A["Doctor/Admin Updates Availability"] --> B["DocterAvailabilityController"]
    B --> C["DocterAvailabilityServiceImpl.updateDocterAvailability"]
    C --> D["Save Updated Availability"]
    D --> E["Trigger Automatic Notification Logic"]
    E --> F["NotificationServiceImpl.sendAutomaticNotificationsForAvailability"]
    F --> G["Find Matching Active Subscriptions"]
    G --> H{"Any Matching Patients?"}
    H -- Yes --> I["Build Notification Message"]
    I --> J["Save Notification Log"]
    H -- No --> K["Finish Without Notification"]
```

### Explanation

When availability changes, the system can automatically notify affected patients.

---

## 8. Subscription Flowchart

```mermaid
flowchart TD
    A["Patient Creates Subscription"] --> B["PatientSubscriptionController"]
    B --> C["PatientSubscriptionServiceImpl.addSubscription"]
    C --> D["Store Subscription In Database"]
    D --> E["Subscription Ready For Future Availability Checks"]
```

### Explanation

Subscriptions are the bridge between patient interest and automatic notifications.

---

## 9. Notification Flowchart

```mermaid
flowchart TD
    A["Notification Triggered"] --> B["NotificationServiceImpl"]
    B --> C["Read Patient + Doctor + Availability Context"]
    C --> D["Build Message"]
    D --> E["Determine Notification Type"]
    E --> F["Create Notification Response"]
    F --> G["Save NotificationLog"]
    G --> H["Return Notification Result"]
```

### Explanation

The current system is structured to support:

- email
- SMS
- push notification

even if the actual external provider integration is added later.

---

## 10. Authentication Flowchart

```mermaid
flowchart TD
    A["Client Calls GET /auth/csrf"] --> B["AuthController.csrf"]
    B --> C["Return CSRF Token + Cookie"]
    C --> D["Client Calls POST /auth/login"]
    D --> E["SecurityConfig / CSRF Validation"]
    E --> F["AuthRateLimitFilter"]
    F --> G["AuthSecurityService"]
    G --> H{"Rate Limit OK?"}
    H -- No --> I["Return 429"]
    H -- Yes --> J["AuthServiceImpl.login"]
    J --> K{"Credentials Valid?"}
    K -- No --> L["Record Login Failure"]
    L --> M["Return 401 or 429"]
    K -- Yes --> N["Generate Access Token + Refresh Token"]
    N --> O["Write Cookies"]
    O --> P["Return AuthResponse"]
```

### Explanation

This combines:

- CSRF
- rate limiting
- lockout
- JWT generation
- cookie-based session behavior

---

## 11. Protected API Request Flow

```mermaid
flowchart TD
    A["Client Sends Request With Auth Cookie"] --> B["JwtAuthenticationFilter"]
    B --> C["JwtService Validates Token"]
    C --> D{"Token Valid?"}
    D -- No --> E["Reject Request"]
    D -- Yes --> F["Set Authentication Context"]
    F --> G["Role Check In SecurityConfig"]
    G --> H["OwnershipAuthorizationService"]
    H --> I{"Authorized?"}
    I -- No --> J["Return 403 FORBIDDEN"]
    I -- Yes --> K["Controller Executes"]
```

### Explanation

This protects resources by:

- login identity
- role
- ownership

---

## 12. Auth Lockout and Redis Sharing Flow

```mermaid
flowchart TD
    A["Failed Login Attempt"] --> B["AuthServiceImpl"]
    B --> C["AuthSecurityService.recordLoginFailure"]
    C --> D["AuthProtectionStore"]
    D --> E{"Redis Enabled?"}
    E -- Yes --> F["RedisAuthProtectionStore"]
    E -- No --> G["InMemoryAuthProtectionStore"]
    F --> H["Shared Failure Count And Lock State"]
    G --> I["Single Instance Failure State"]
    H --> J["Lock Username/IP After Threshold"]
```

### Explanation

This is the production-grade part of auth protection.

- with Redis enabled, lockout state is shared across instances
- with in-memory mode, state is local to one app instance

---

## 13. Monitoring And Observability Flow

```mermaid
flowchart TD
    A["Application Runtime"] --> B["Structured Logs"]
    A --> C["RequestCorrelationFilter"]
    A --> D["Actuator Endpoints"]
    D --> E["Health Endpoint"]
    D --> F["Metrics Endpoint"]
    D --> G["Prometheus Endpoint"]
    H["AuthAuditService"] --> G
```

### Explanation

Monitoring support includes:

- health checks
- Prometheus metrics
- auth security counters
- structured logs with request ids

---

## 14. Database Architecture Diagram

```mermaid
erDiagram
    HOSPITAL ||--o{ DOCTER : has
    DOCTER ||--o{ DOCTER_AVAILABILITY : owns
    PATIENT ||--o{ PATIENT_SUBSCRIPTION : creates
    PATIENT ||--o{ NOTIFICATION_LOG : receives
    AUTH_USER }o--|| PATIENT : linked_to
    AUTH_USER }o--|| DOCTER : linked_to
    AUTH_USER ||--o{ REFRESH_TOKEN : owns
```

### Explanation

Main relationships:

- one hospital can have many doctors
- one doctor can have many availability rows
- one patient can have many subscriptions
- one patient can receive many notifications
- one auth user can be linked to a doctor or patient
- one auth user can have many refresh sessions

---

## 15. Production Deployment Diagram

```mermaid
flowchart LR
    A["Client / Browser / Postman"] --> B["HTTPS App Port 8080"]
    A --> C["HTTPS Management Port 9090"]
    B --> D["Spring Boot Application"]
    D --> E["MySQL"]
    D --> F["Redis"]
    C --> G["Actuator / Prometheus"]
```

### Explanation

- normal APIs run on app port
- monitoring APIs run on management port
- MySQL stores business data
- Redis stores shared auth protection state

---

## 16. Two-Instance Redis Verification Diagram

```mermaid
flowchart LR
    A["Instance 1 : 8080 / 9090"] --> R["Redis"]
    B["Instance 2 : 8081 / 9091"] --> R
    U["Failed Login Attempts On Instance 1"] --> A
    A --> R
    R --> B
    B --> X["Immediate 429 On Instance 2"]
```

### Explanation

This is the exact production-like verification already completed.

It proved:

- rate-limit and lockout state are shared through Redis
- the system behaves correctly in multi-instance mode

---

## 17. End-To-End System Flow

```mermaid
flowchart TD
    A["Patient Searches Doctor"] --> B["Search Availability"]
    B --> C{"Available?"}
    C -- Yes --> D["Return Doctor Available"]
    C -- No --> E["Recommend Alternate Doctor"]
    E --> F["Patient May Subscribe"]
    F --> G["Admin Updates Availability Later"]
    G --> H["System Finds Matching Subscriptions"]
    H --> I["Notification Is Generated"]
    I --> J["Patient Receives Updated Information"]
```

### Explanation

This diagram summarizes the full business vision of the project.

---

## 18. How To Use This File

You can:

- open it in Markdown preview
- show diagrams during presentation
- export it to PDF
- keep it as architecture documentation

---

## 19. Final Note

This file is the visual companion to:

- `FULL_PROJECT_GUIDE.md`
- `PDF_READY_PROJECT_GUIDE.md`

Use this file when you want architecture and process explanation in diagram form instead of only paragraphs.

