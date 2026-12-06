# Architecture — API Management Service

## Role in GateFlow

The API Management Service is the implemented control-plane component. It manages organizations, tenant users, route metadata, configuration history, and audit records. Smart Gateway Service and Analytics Service are planned components, not completed services in this repository.

## High-level component view

```mermaid
flowchart LR
  Client[Admin UI / API Client] --> API[API Management Service]
  API --> Security[Spring Security + JWT]
  API --> Controllers[REST Controllers]
  Controllers --> Services[Business Services]
  Services --> Tenant[Tenant Context]
  Services --> Repositories[Spring Data JPA]
  Repositories --> DB[(PostgreSQL)]
  Services --> Audit[Audit Records]
  Services --> Versions[Route Version Snapshots]
  Services --> Events[Spring Application Events]
  Events --> Kafka[Kafka Publisher]
  Kafka --> Topic[Configuration Topic]
```

## Main layers

### Controllers
- `AuthenticationController`
- `HealthController`
- `PlatformOrganizationController`
- `TenantOrganizationContoller`
- `TenantRouteController`
- `GatewayConfigurationController`

### Services
- `AuthenticationService`: validates credentials and issues JWTs.
- `OrganizationService`: manages organizations and tenant administrators.
- `RouteService`: validates and manages routes, snapshots, audit records, and gateway route retrieval.
- `TenantContext`: resolves the authenticated tenant from JWT claims.
- `AuditService`: records actor, action, resource, correlation ID, result, and duration.
- `HealthService`: checks database connectivity using `SELECT 1`.
- `GatewayConfigurationEventService`: publishes Spring application events for configuration changes.
- `GatewayConfigurationKafkaPublisher`: sends committed configuration-change events to Kafka.

## Tenant isolation

The login JWT includes the username as `sub`, the role in `role`, and (for tenant-associated users) the `organizationId`. `TenantContext` reads the organization ID from the JWT and loads the organization. Tenant operations reject missing tenant identity and organizations that are not ACTIVE. Route lookup is scoped by both route database ID and organization ID.

Platform-level accounts may have no organization ID; tenant-scoped operations require one.

## Route configuration lifecycle

1. Tenant administrator submits route configuration.
2. `RouteService` resolves the tenant from the JWT.
3. The service validates path prefix, target URL, target path prefix, HTTP methods, and header rules.
4. The route is stored with configuration version 1.
5. A serialized route snapshot is stored in `route_configuration_versions`.
6. An audit record is stored.
7. A Spring application event is published.
8. A transactional event listener publishes the event to Kafka after transaction commit.

Updates and activation/deactivation increment the version and save another snapshot. Deletion saves a final DELETED snapshot before deleting the route.

## Audit behavior

Audit records contain the actor (authenticated principal, or `system`), organization, action, resource type and ID, `correlationId` request header, execution duration in milliseconds, result, details, and timestamp.

## Kafka boundary

The code defines a Kafka topic and a transactional event listener that sends configuration-change events after commit. A reachable broker is required. This service does not itself demonstrate a runtime gateway consuming those messages or proxying live traffic.