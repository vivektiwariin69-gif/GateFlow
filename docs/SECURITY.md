# Authentication and Authorization

## Authentication

`POST /api/auth/login` looks up a management user by username, checks that the account is enabled, and verifies the submitted password against its stored hash using the configured BCrypt `PasswordEncoder`.

Successful login creates a JWT signed with HS256. Claims include issuer `GateFlow-api-management`, subject (username), issued-at and expiry timestamps, `role`, and `organizationId` when the user belongs to an organization.

The response contains the token, token type (`Bearer`), expiry seconds, role, and organization ID.

## Using the token

Send `Authorization: Bearer <JWT>` on protected requests. Spring Security is configured as a stateless resource server; CSRF is disabled and session creation policy is STATELESS.

## Authorization rules

| Path | Access |
|---|---|
| `/`, `/index.html`, `/styles.css`, `/app.js`, `/favicon.ico` | Public |
| `/health` | Public |
| `/api/auth/login` | Public |
| `/api/platform/organizations/**` | `PLATFORM_ADMIN` |
| `/api/tenant/**` | `TENANT_ADMIN` |
| `/api/gateway/**` | `GATEWAY_SERVICE` or `GATEWAY_ADMIN` |
| Other requests | Authenticated |

Authorities are derived from the `role` JWT claim with the `ROLE_` prefix. A claim `TENANT_ADMIN` becomes `ROLE_TENANT_ADMIN`.

## Tenant context

`TenantContext` reads `organizationId` from the authenticated JWT and loads that organization. Tenant operations reject requests without an organization claim and reject organizations whose status is not ACTIVE.

## Passwords and signing key

- Passwords are stored as BCrypt hashes.
- JWT signing/verification uses the Base64-decoded `JWT_SECRET` environment variable.
- Keep database credentials and signing secrets out of source control.
- Rotate any secret that has been committed or shared, then replace it with a newly generated value.

## Role seed observation

The current role migration seeds `PLATFORM_ADMIN`, `TENANT_ADMIN`, and `GATEWAY_ADMIN`. `SecurityConfig` also allows `GATEWAY_SERVICE` on `/api/gateway/**`, but the role seed migration does not insert `GATEWAY_SERVICE`. Seed that role if a distinct account using it is intended.

This document describes the current code; it is not a full production security assessment.