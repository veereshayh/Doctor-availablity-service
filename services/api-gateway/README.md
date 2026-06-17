# API Gateway

Target port: `8080`

Owns:

- Public backend entry point
- Route forwarding
- CORS
- Request correlation IDs
- JWT validation before forwarding protected requests

Routes:

- `/auth/**` -> Auth Service
- `/doctor/**` -> Doctor Service
- `/hospital/**` -> Doctor Service
- `/patient/**` -> Patient Service
- `/patient/search/**` -> Patient Service
- `/doctoravailability/**` -> Availability Service
- `/doctor-weekly-schedule/**` -> Availability Service
- `/subscription/**` -> Notification Service
- `/notifications/**` -> Notification Service
- `/admin/**` -> Admin Service

Frontend should call only this service in production.

