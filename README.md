# Arivoli Organization Service

Multi-tenant organization hierarchy service for Arivoli Academy.

| | |
|---|---|
| **Port** | `8085` |
| **Context path** | `/api/organization` |
| **Health** | `GET /api/organization/actuator/health` |
| **Swagger (local)** | `http://localhost:8085/api/organization/swagger-ui.html` |

## Purpose

This service owns **tenant and organization structure**:

- Tenants and tenant application enablement
- Organizations, units, members, and locations

It does **not** own authentication, credentials, roles, or permissions — those belong to **arivoli-auth-service**.

| arivoli-auth-service | arivoli-organization-service |
|----------------------|------------------------------|
| Signup / signin | Tenant & org hierarchy |
| JWT issuing | JWT validation only |
| Roles & permissions | Permission checks via JWT claims |
| Permission seed (`ORGANIZATION_*`) | Enforces those permissions |

Default database: `arivoli_organization_db`

## Tech stack

- Java 21, Spring Boot 3.4
- PostgreSQL + Flyway (H2 in-memory for zero-setup dev)
- Spring Data JPA, Lombok, MapStruct, Maan frameworks

## API endpoints

Base URL (local): **http://localhost:8085/api/organization**

| Method | Path | Permission |
|--------|------|------------|
| POST/GET/PUT/PATCH | `/v1/tenants` | ORGANIZATION_TENANT_* |
| POST/GET/PATCH | `/v1/tenant-applications` | ORGANIZATION_APPLICATION_* |
| GET | `/v1/tenants/{tenantId}/applications` | ORGANIZATION_APPLICATION_VIEW |
| POST/GET/PUT/PATCH | `/v1/organizations` | ORGANIZATION_* |
| GET | `/v1/tenants/{tenantId}/organizations` | ORGANIZATION_VIEW |
| POST/GET/PUT | `/v1/organization-units` | ORGANIZATION_UNIT_* |
| GET | `/v1/organizations/{organizationId}/units[/tree]` | ORGANIZATION_UNIT_VIEW |
| POST/GET/PUT | `/v1/organization-members` | ORGANIZATION_MEMBER_* |
| GET | `/v1/organizations/{organizationId}/members` | ORGANIZATION_MEMBER_VIEW |
| GET | `/v1/users/{userId}/organization-memberships` | ORGANIZATION_MEMBER_VIEW |
| POST/GET/PUT | `/v1/locations` | ORGANIZATION_LOCATION_* |
| GET | `/v1/organizations/{organizationId}/locations` | ORGANIZATION_LOCATION_VIEW |

---

## Local development

### Prerequisites

- Java 21
- Local PostgreSQL with database `arivoli_organization_db` (shared compose recommended)
- **arivoli-auth-service** running (for JWT tokens) when testing protected APIs

### Profiles

| Profile | Database | When to use |
|---------|----------|-------------|
| **`local`** (default) | PostgreSQL on localhost | Normal local development |
| **`h2`** | In-memory H2 | Quick smoke tests without Postgres |
| **`docker`** | PostgreSQL in Compose | Container runs |
| **`gcp`** | Cloud SQL PostgreSQL | Cloud Run |

### Option A — PostgreSQL (default)

**1. Start shared Postgres** (from orchestration compose if available).

**2. Ensure `env/env.local.dev` exists** (copy from `env/env.local.example` if needed).

**3. Run:**

```bash
./gradlew bootRun
```

Verify:

```bash
curl http://localhost:8085/api/organization/actuator/health
```

### Option B — H2 (no Postgres)

```bash
SPRING_PROFILES_ACTIVE=h2 ./gradlew bootRun
```

## Build & test

```bash
./gradlew test
./gradlew bootJar
./gradlew clean build
```

## Deployment

See [deploy/GCP.md](deploy/GCP.md) for Cloud Run steps.
