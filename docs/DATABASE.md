# Database Schema and Migrations

## Database technology

The service uses PostgreSQL with Spring Data JPA/Hibernate. Flyway is enabled and loads SQL migrations from `src/main/resources/db/migration`. Hibernate uses `ddl-auto=validate`, so Flyway creates the schema and Hibernate validates the mappings.

## Migrations

| Migration | Purpose |
|---|---|
| `V1__create_api_management_schema.sql` | Creates organization, role, user, route, route-method, header-rule, route-version, and audit tables |
| `V2__seed_management_roles.sql` | Seeds PLATFORM_ADMIN, TENANT_ADMIN, and GATEWAY_ADMIN |
| `V3__seed_platform_accounts.sql` | Inserts initial platform-admin and gateway-service user records with BCrypt password hashes |

## Tables

### organizations
Stores organization name, slug, status (`PENDING`, `ACTIVE`, `SUSPENDED`, `DELETED`), and created/updated/deleted timestamps.

### roles
Stores role names used by management users and JWT authorization.

### management_users
Stores username, password hash, enabled flag, role, optional organization, and timestamps. The migration declares a unique username and a unique organization ID. Under PostgreSQL unique-constraint behavior, multiple rows may have NULL organization IDs, while a non-null organization ID can occur only once.

### api_routes
Stores organization-scoped route ID, name, path pattern, target base URL and path prefix, optional requests-per-minute limit, response timeout, idempotency and active flags, configuration version, and timestamps. Organization ID plus route ID is unique.

### route_allowed_methods
Stores allowed HTTP methods for a route. The route foreign key cascades on delete.

### route_header_rules
Stores route-associated header rules with direction (`REQUEST` or `RESPONSE`), action (`ADD` or `REMOVE`), header name, optional header value, and timestamps.

### route_configuration_versions
Stores organization, route ID, version number, change type, serialized configuration snapshot, and creation time. Organization + route ID + version number is unique.

### control_plane_audit_records
Stores optional organization, actor, action, resource type and ID, correlation ID, duration, result, details, and creation time.

## Relationships

- Organizations own API routes and may have management users.
- Management users reference a role and may reference an organization.
- Routes own allowed-method entries and header rules.
- Route configuration versions and audit records can be associated with an organization.

## Operational notes

- Back up PostgreSQL before production migrations.
- Do not edit already-applied Flyway migrations in deployed environments; add a new versioned migration.
- Keep database credentials in environment variables.