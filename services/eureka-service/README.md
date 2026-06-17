# Eureka Service

Target port: `8761`

Owns:

- Service registry
- Service discovery dashboard
- Instance registration for microservices

Current implementation:

- Eureka server
- `/actuator/health`
- Eureka dashboard on `/`

Notes:

- This service uses Spring Cloud Netflix Eureka.
- Other services register as Eureka clients using `spring-cloud-starter-netflix-eureka-client`.
- API Gateway still uses explicit service URLs today; switching gateway routing to discovery-based lookup can be the next step.
