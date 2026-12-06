# API Reference — API Management Service

This reference reflects the controller mappings, request DTOs, security rules, and service logic currently present in the repository.

## Base URL

`http://localhost:8081`

## Authentication

`POST /api/auth/login` is public. Request:
```json
{"username":"your-username","password":"your-password"}
```
On success, the response contains `token`, `tokenType` (`Bearer`), `expiresInSeconds`, `role`, and `organisationId` (null for platform-level accounts). Send the token as `Authorization: Bearer <JWT>` to protected endpoints.

## Health

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | `/health` | Public | Returns application status, database status, and timestamp |

## Platform organization administration

All routes below require `PLATFORM_ADMIN`.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/platform/organizations` | Create an organization |
| GET | `/api/platform/organizations` | List organizations not marked DELETED |
| GET | `/api/platform/organizations/{id}` | Get an organization |
| PUT | `/api/platform/organizations/{id}` | Update organization name and slug |
| PATCH | `/api/platform/organizations/{id}/status` | Change organization status |
| DELETE | `/api/platform/organizations/{id}` | Soft-delete an organization |
| POST | `/api/platform/organizations/{organizationId}/tenant-admin` | Create the tenant administrator |
| GET | `/api/platform/organizations/{organizationId}/tenant-admin` | Get the tenant administrator |
| GET | `/api/platform/organizations/{organizationId}/tenant-admins` | List tenant administrators |
| PUT | `/api/platform/organizations/{organizationId}/tenant-admin` | Update the tenant administrator |
| DELETE | `/api/platform/organizations/{organizationId}/tenant-admin` | Delete the tenant administrator |

Organization request:
```json
{"name":"Example Organization","slug":"example-organization"}
```
Name is required (maximum 150 characters). Slug is required (maximum 100 characters) and must use lowercase letters/numbers separated by single hyphens.

Status request:
```json
{"status":"ACTIVE"}
```
Enum values are `PENDING`, `ACTIVE`, `SUSPENDED`, and `DELETED`. The status endpoint rejects `DELETED`; use DELETE for soft deletion.

Tenant administrator request:
```json
{"username":"tenant-admin","password":"change-this-password","enabled":true}
```
Username is required (maximum 100 characters). Password is required (8–100 characters). The service enforces one tenant administrator per organization and globally unique usernames.

## Tenant organization profile

These endpoints require `TENANT_ADMIN` and resolve the organization from the JWT `organizationId` claim.

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/tenant/organizations` | Get the current tenant organization |
| PUT | `/api/tenant/organizations` | Update the current tenant organization name |

Update request: `{"name":"Updated Organization Name"}`.

## Tenant route management

These endpoints require `TENANT_ADMIN` and are scoped to the authenticated tenant.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/tenant/routes` | Create a route |
| GET | `/api/tenant/routes` | List current tenant routes |
| GET | `/api/tenant/routes/{id}` | Get a tenant-owned route by database ID |
| PUT | `/api/tenant/routes/{id}` | Update a route |
| PATCH | `/api/tenant/routes/{id}/status` | Activate/deactivate a route |
| DELETE | `/api/tenant/routes/{id}` | Save a final version snapshot, then delete the route |
| GET | `/api/tenant/route-versions/{routeId}` | Get route configuration versions |
| GET | `/api/tenant/audit-records` | List current tenant audit records |

Route create/update request shape:
```json
{
  "routeId": "orders-api",
  "name": "Orders API",
  "pathPattern": "/example-organization/orders/**",
  "targetBaseUrl": "https://orders.example.com",
  "targetPathPrefix": "/v1",
  "requestsPerMinute": 120,
  "responseTimeoutMs": 5000,
  "idempotencyEnabled": false,
  "active": true,
  "allowedMethods": ["GET", "POST"],
  "headerRules": [{"direction":"REQUEST","action":"ADD","headerName":"X-Platform","headerValue":"GateFlow"}]
}
```

Implemented route validation:
- Required route ID, name, path pattern, target base URL, target path prefix, and at least one allowed HTTP method.
- `requestsPerMinute`, if provided, must be at least 1.
- `pathPattern` must begin with `/{organization-slug}/`.
- `targetPathPrefix` must begin with `/`.
- `targetBaseUrl` must be a valid HTTP/HTTPS URL with a host.
- Allowed methods are normalized to uppercase and checked against Spring `HttpMethod` values.
- Header direction must be `REQUEST` or `RESPONSE`; action must be `ADD` or `REMOVE`.
- ADD header rules require a non-empty value.
- Route ID cannot be changed in an update request.

Route status request: `{"active":true}`.

## Gateway configuration retrieval

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | `/api/gateway/routes` | `GATEWAY_SERVICE` or `GATEWAY_ADMIN` | Retrieve active route configuration records |

This endpoint returns route configuration records. This module alone does not demonstrate a runtime proxy/data plane forwarding live traffic.

## Response status notes

Controllers explicitly return 201 for create operations, 200 for successful reads/updates/login, and 204 for delete operations. Exact error JSON is not specified here because the exception-handler response contract is not documented in this reference.