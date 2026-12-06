# GateFlow

GateFlow is a multi-tenant API gateway platform project. The currently implemented component in this repository is the **API Management Service**, which provides control-plane functionality for organizations, tenant administrators, API route definitions, configuration history, and audit records.

> **Project status:** API Management Service is implemented. Smart Gateway Service and Analytics Service are planned components and are not represented as completed implementations here.

## Components

| Component | Status | Responsibility |
|---|---|---|
| API Management Service | Implemented | Organization and tenant administration, authentication, route management, version snapshots, audit records, and Kafka configuration-change publishing |
| Smart Gateway Service | Planned | Runtime gateway component |
| Analytics Service | Planned | Analytics component |

## API Management Service

- Spring Boot 4.1.2, Java 27, Maven
- PostgreSQL, Spring Data JPA / Hibernate, Flyway
- Spring Security, JWT resource-server support, BCrypt password hashing
- Spring Kafka and Jakarta Bean Validation
- Local port: `8081`

### Implemented capabilities

- JWT login and role-based access for platform, tenant, and gateway API namespaces.
- Organization CRUD, status management, and tenant administrator management.
- Tenant-scoped organization profile and API route management.
- Route HTTP-method allow-lists and request/response header rules.
- Route configuration version snapshots and control-plane audit records.
- Application events that publish configuration-change messages to Kafka after transaction commit.
- Database health check using `SELECT 1`.

## Documentation

- [API reference](docs/API.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Authentication and authorization](docs/SECURITY.md)
- [Database schema and migrations](docs/DATABASE.md)
- [Local setup](docs/SETUP.md)

## Quick start

1. Install JDK 27, Maven, PostgreSQL, and (when testing messaging) a Kafka broker.
2. Create the PostgreSQL database configured for the service.
3. Set the environment variables described in [Local setup](docs/SETUP.md).
4. From `API-Management-Service`, run `mvn spring-boot:run`.
5. Check `GET http://localhost:8081/health`.

Flyway applies SQL migrations from `src/main/resources/db/migration`. Hibernate uses `ddl-auto=validate`, so it validates the schema instead of creating tables.

## Scope note

This service manages route metadata and publishes configuration-change events. The presence of Kafka publishing code does not establish that a runtime gateway is consuming those messages or forwarding live traffic. That belongs to the planned Smart Gateway Service.

## Contributing

Create a feature or documentation branch from `main`, make changes on that branch, and open a pull request. Avoid committing directly to `main`.