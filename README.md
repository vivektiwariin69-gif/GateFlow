# GateFlow – API Gateway Platform

**A Modular API Gateway Platform Built with Spring Boot**

GateFlow is a backend-focused API Gateway platform designed to provide centralized API management, organization-level access control, secure authentication, and API route configuration.

The project follows a modular, microservices-oriented architecture. Its goal is to make API management easier by providing a centralized control plane through which organizations can manage API routes, access permissions, configuration rules, and operational activities.

The platform is currently under active development.

---

## Project Status

| Component | Status |
|---|---|
| API Management Service | In Development / Implemented Initial Module |
| Smart Gateway Service | Planned |
| Analytics Service | Planned |

Currently, development is focused on building the API Management Service as the foundation of GateFlow.

---

## 1. Project Vision

Managing multiple APIs across different organizations can become difficult when API configurations, authentication, access permissions, and route management are handled independently.

GateFlow aims to address this by introducing a centralized API management platform.

The long-term vision is to provide:

- Centralized API route management
- Organization and tenant management
- Secure authentication and authorization
- Configurable API routing
- Request and response header configuration
- Versioned route configurations
- Audit logging
- Communication between platform services
- API traffic analytics

---

## 2. Architecture Overview

GateFlow is planned as a modular platform consisting of three independent services.

### Planned Service Architecture

```text
                   GATEFLOW PLATFORM
                          |
          +---------------+---------------+
          |               |               |
          v               v               v
   API Management     Smart Gateway    Analytics
      Service            Service        Service
          |               |               |
          v               v               v
     PostgreSQL       Backend APIs    Analytics DB
          |
     Route Configurations
     Organizations
     Management Users
     Roles
     Audit Records
     Configuration Versions
```

*Note: This represents the planned platform architecture. Only the API Management Service is currently implemented as a project module.*

---

# 3. API Management Service

The API Management Service is the first developed module of GateFlow.

It acts as the management and control layer responsible for maintaining organizations, management users, API routes, route configurations, and related administrative records.

**Application Port:** `8081`

### Core Responsibilities

- Organization management
- Tenant administration
- Management user authentication
- Role-based access control
- API route management
- Route header rules
- Route configuration versioning
- Audit record management
- Gateway configuration change events
- Application and database health checks

---

## 4. Technology Stack

| Technology | Purpose |
|---|---|
| Java | Backend programming language |
| Spring Boot | Application framework |
| Spring Web MVC | HTTP and REST API handling |
| Spring Data JPA | Database persistence |
| Hibernate | ORM |
| PostgreSQL | Relational database |
| Spring Security | Application security |
| JWT | Token-based authentication |
| Flyway | Database schema migrations |
| Maven | Dependency and build management |
| Lombok | Boilerplate code reduction |
| Apache Kafka | Planned/configured configuration-event communication |

The application also includes a basic static web interface using HTML, CSS, and JavaScript.

---

# 5. Implemented Features

## 5.1 Organization Management

GateFlow includes organization-level management to support a multi-tenant platform.

Organizations are represented as independent records in the database.

The organization management module provides the foundation for:

- Organization records
- Organization status management
- Organization-level route ownership
- Tenant administration
- Organization-related data access

## 5.2 Authentication and Security

The API Management Service uses Spring Security and JWT-based authentication.

The authentication module includes:

- Management user authentication
- JWT-based token configuration
- Token expiration configuration
- Role-based access control foundation
- Secured application resources

JWT expiration is configurable through application properties.

Sensitive credentials and JWT signing secrets should be supplied through environment variables rather than committed to source control.

## 5.3 Tenant Administration

The application includes tenant administration functionality.

Tenant-related components include:

- ManagementUser
- Organization
- Role
- TenantContext
- TenantAdminResponse

These components establish the foundation for managing users and permissions within organizations.

## 5.4 API Route Management

The Route Management module is responsible for maintaining API route configurations.

The route model includes fields such as:

- Route ID
- Route name
- Path pattern
- Target base URL
- Target path prefix
- Allowed HTTP methods
- Requests per minute
- Response timeout
- Idempotency configuration
- Active/inactive status

Route-related validation is handled through request DTOs and Jakarta Validation annotations.

## 5.5 Route Header Rules

The application includes a separate entity for route header rules.

`RouteHeaderRule` maintains header-related configuration associated with an API route.

The model includes:

- Route association
- Direction
- Action
- Header name
- Header value
- Creation timestamp
- Update timestamp

This provides a foundation for configuring request-side and response-side header behavior.

## 5.6 Route Configuration Versioning

The application includes a `RouteConfigurationVersion` entity and corresponding repository.

The purpose of this module is to maintain version-related records for route configurations.

It establishes a foundation for tracking changes to API route configurations over time.

## 5.7 Audit Logging

GateFlow includes an audit logging module.

Important components:

- `ControlPlaneAuditRecord`
- `ControlPlaneAuditRecordRepository`
- `AuditService`

Audit-related functionality provides a foundation for recording administrative activities and maintaining operational history.

## 5.8 Gateway Configuration Events

The application contains gateway configuration event components:

- `GatewayConfigurationChangeEvent`
- `GatewayConfigurationEventService`
- `GatewayConfigurationKafkaPublisher`

These components establish an event-driven communication layer for gateway configuration changes.

Apache Kafka is configured as the messaging integration. A running Kafka broker is required for actual broker communication.

---

# 6. Database Design

PostgreSQL is used as the primary relational database for the API Management Service.

Spring Data JPA and Hibernate are used for persistence and entity mapping.

### Main Domain Entities

| Entity | Responsibility |
|---|---|
| Organization | Organization records |
| ManagementUser | Management user records |
| Role | Role information |
| ApiRoute | API route configuration |
| RouteHeaderRule | Route header configuration |
| RouteConfigurationVersion | Route configuration versions |
| ControlPlaneAuditRecord | Audit history |

### Database Migration

Flyway is used to manage database schema changes.

Migration files are maintained under:

```text
src/main/resources/db/migration/
```

Current migration files:

```text
V1__create_api_management_schema.sql
V2__seed_management_roles.sql
V3__seed_platform_accounts.sql
```

The application uses Hibernate schema validation rather than automatic schema creation.

This allows database structure to be managed through version-controlled migration scripts.

---

# 7. Project Structure

```text
API-Management-Service/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── in/vivek/gateflow/
│   │   │       └── API_Management_Service/
│   │   │           │
│   │   │           ├── DTO/
│   │   │           │   ├── RequestDTO/
│   │   │           │   └── ResponseDTO/
│   │   │           │
│   │   │           ├── Entity/
│   │   │           ├── Exception/
│   │   │           ├── Repositiory/
│   │   │           ├── Service/
│   │   │           ├── event/
│   │   │           └── Application.java
│   │   │
│   │   └── resources/
│   │       ├── db/
│   │       │   └── migration/
│   │       ├── static/
│   │       └── application.properties
│   │
│   └── test/
│
├── pom.xml
└── .gitignore
```

---

# 8. Getting Started

### Prerequisites

Install the following before running the service:

- Java version compatible with the project configuration
- Maven
- PostgreSQL
- IntelliJ IDEA or another Java IDE

Apache Kafka is needed when running the Kafka messaging integration.

### Step 1: Clone the Repository

```bash
git clone https://github.com/vivektiwariin69-gif/GateFlow.git
```

```bash
cd GateFlow
```

### Step 2: Open the API Management Service

Currently, the service is maintained in the `feature/api-management-service` branch.

```bash
git checkout feature/api-management-service
```

### Step 3: Configure Environment Variables

Configure the following environment variables in your IDE or operating system:

```properties
SERVER_PORT=8081

DB_URL=jdbc:postgresql://localhost:5432/Gateflow_Db_project
DB_USERNAME=postgres
DB_PASSWORD=your_database_password

JWT_SECRET=your_generated_jwt_secret
JWT_EXPIRATION_SECONDS=3600

GATEFLOW_KAFKA_SERVERS=localhost:9092
GATEFLOW_CONFIGURATION_TOPIC=gateway-configuration
```

Do not commit actual database credentials or JWT secrets to GitHub.

### Step 4: Run the Application

Using Maven:

```bash
mvn spring-boot:run
```

Or run the main Spring Boot application class from IntelliJ IDEA.

The service is configured to run on:

```text
http://localhost:8081
```

---

# 9. Configuration Management

The application uses Spring Boot externalized configuration.

Important configuration areas include:

- Application name and server port
- PostgreSQL connection
- Hibernate schema validation
- Flyway migration settings
- JWT expiration and signing secret
- Kafka bootstrap server
- Kafka configuration topic
- Application logging

Sensitive configuration values should be managed through environment variables.

---

# 10. Future Development

The following modules are planned for future development.

### Smart Gateway Service

Planned responsibility:

- Receive incoming API requests
- Resolve configured API routes
- Apply routing and forwarding logic
- Integrate with API Management Service configuration
- Apply configured gateway policies

### Analytics Service

Planned responsibility:

- Collect API request events
- Track request statistics
- Monitor response times
- Analyze API usage
- Provide reporting and analytics

These services are not yet included in the current implementation.

---

# 11. Development Approach

GateFlow is being developed incrementally.

The API Management Service establishes the foundation for the platform. Additional services will be introduced independently and integrated as the project evolves.

The repository uses a feature-branch workflow for development.

---

# 12. Project Status and Contributions

GateFlow is an actively developing personal software project.

The architecture and functionality will evolve as additional services are implemented.

Feedback, suggestions, and technical discussions are welcome.

---

**Built with Java, Spring Boot, PostgreSQL, and a microservices-oriented approach.**

GitHub Repository: https://github.com/vivektiwariin69-gif/GateFlow
