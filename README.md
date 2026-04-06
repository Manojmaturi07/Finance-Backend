# Finance Dashboard Backend

Production-oriented REST API for a finance dashboard: **role-based access control (RBAC)**, **financial records** with **soft delete** and **audit fields**, **dashboard aggregates** with **optional caching**, **JWT** (or HTTP Basic), **structured logging**, **validation**, **global error handling**, **per-IP rate limiting**, and **OpenAPI (Swagger)** documentation.

## Architecture

```mermaid
flowchart LR
  Client[HTTP Client] --> Filters[Rate limit + JWT]
  Filters --> Controllers[Controllers @PreAuthorize]
  Controllers --> Services[Services + cache eviction]
  Services --> JPA[JPA repositories + specifications]
  JPA --> DB[(MySQL / H2)]
  Services --> Cache[Caffeine dashboard cache]
```

- **Controllers** expose REST endpoints and enforce **method-level security** (`@PreAuthorize`). They delegate to services and do not contain business rules.
- **Services** implement use cases, logging, and **cache eviction** when financial data changes.
- **Persistence** uses Spring Data JPA. Financial records use a **soft delete** flag (`is_deleted`); all list/aggregate queries exclude deleted rows. **JPA auditing** fills `created_at`, `updated_at`, and `created_by` (when the current user is authenticated).
- **Security** uses Spring Security with **JWT Bearer** tokens (default) or **HTTP Basic** when JWT is disabled. Roles map to authorities `ROLE_VIEWER`, `ROLE_ANALYST`, `ROLE_ADMIN`.

## Stack

| Layer | Technology |
|--------|------------|
| Runtime | Java 17 |
| Framework | Spring Boot 3.2.x |
| Persistence | Spring Data JPA (Hibernate), MySQL 8 (dev) / H2 (tests, `local` profile) |
| Security | Spring Security, `@EnableMethodSecurity`, optional JWT (JJWT) |
| Docs | springdoc-openapi (Swagger UI) |
| Cache | Spring Cache + Caffeine (`dashboard` cache, 5-minute TTL) |
| Build | Maven |

## Role-based access

| Role | Users API | Records API | Dashboard API |
|------|-----------|-------------|----------------|
| **VIEWER** | Read (`GET /users`, `GET /users/{id}`) | Read (`GET /records`, `GET /records/{id}`), recent transactions | **Recent transactions only** (`GET /dashboard/recent-transactions`) |
| **ANALYST** | Same as VIEWER | Same as VIEWER | **All analytics**: summary, category totals, monthly trends, recent transactions |
| **ADMIN** | Full CRUD on users | Full CRUD on records (create/update/**soft delete**) | All analyst capabilities |

Method security uses `hasRole` / `hasAnyRole` with enum names `VIEWER`, `ANALYST`, `ADMIN` (Spring maps them to `ROLE_*` authorities).

## API overview

Base path: `/api/v1`

### Authentication

| Method | Path | Roles | Description |
|--------|------|-------|-------------|
| `POST` | `/auth/login` | Public (`permitAll`) | JSON body → JWT when `app.security.jwt.enabled=true` |

**Sample request**

```json
{
  "email": "admin@example.com",
  "password": "Admin123!"
}
```

**Sample response (200)**

```json
{
  "token": "<jwt>",
  "type": "Bearer",
  "userId": 1,
  "email": "admin@example.com",
  "role": "ADMIN"
}
```

In Swagger: **Authorize** with `Bearer <token>`.

### Users

| Method | Path | Roles | Description |
|--------|------|-------|-------------|
| `GET` | `/users` | VIEWER, ANALYST, ADMIN | List users |
| `GET` | `/users/{id}` | VIEWER, ANALYST, ADMIN | Get user |
| `POST` | `/users` | ADMIN | Create user |
| `PUT` | `/users/{id}` | ADMIN | Update user |
| `DELETE` | `/users/{id}` | ADMIN | Hard-delete user |

### Financial records

| Method | Path | Roles | Description |
|--------|------|-------|-------------|
| `GET` | `/records` | VIEWER, ANALYST, ADMIN | Paged list (**non-deleted** only); query: `dateFrom`, `dateTo`, `category`, `type`, Spring `page`, `size`, `sort` |
| `GET` | `/records/{id}` | VIEWER, ANALYST, ADMIN | Get one (**non-deleted**) |
| `POST` | `/records` | ADMIN | Create |
| `PUT` | `/records/{id}` | ADMIN | Update |
| `DELETE` | `/records/{id}` | ADMIN | **Soft delete** (no row removal) |

**Sample create request**

```json
{
  "amount": 99.5,
  "type": "INCOME",
  "category": "Salary",
  "recordDate": "2026-04-01",
  "notes": "Monthly",
  "userId": 1
}
```

**Sample record response (fields include audit metadata)**

```json
{
  "id": 1,
  "amount": 99.5,
  "type": "INCOME",
  "category": "Salary",
  "recordDate": "2026-04-01",
  "notes": "Monthly",
  "userId": 1,
  "createdAt": "2026-04-06T12:00:00Z",
  "updatedAt": "2026-04-06T12:00:00Z",
  "createdBy": "admin@example.com"
}
```

**Validation rules (records)**

- `amount` > 0  
- `type` is `INCOME` or `EXPENSE` (JSON enum)  
- `recordDate` must not be in the future (`@PastOrPresent`)

### Dashboard

| Method | Path | Roles | Description |
|--------|------|-------|-------------|
| `GET` | `/dashboard/summary` | ANALYST, ADMIN | Income, expense, net; optional `from`, `to` (cached) |
| `GET` | `/dashboard/category-totals` | ANALYST, ADMIN | Category totals; optional `from`, `to` (cached) |
| `GET` | `/dashboard/monthly-trends` | ANALYST, ADMIN | Monthly series; **required** `from`, `to` (cached) |
| `GET` | `/dashboard/recent-transactions` | VIEWER, ANALYST, ADMIN | Recent **non-deleted** records; `limit` (default 10, max 100) |

## Error format

Errors return a consistent JSON body:

```json
{
  "timestamp": "2026-04-06T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/records",
  "fieldErrors": [
    { "field": "recordDate", "message": "Record date must not be in the future" }
  ]
}
```

`fieldErrors` may be omitted when not applicable.

## Operational features

| Feature | Behavior |
|---------|----------|
| **Dashboard cache** | Caffeine cache `dashboard` (5 min TTL, max 500 entries). Evicted when records are created, updated, or soft-deleted. |
| **Rate limiting** | Optional per-IP sliding window on `/api/**` (default **120 req/min**). Configure `app.rate-limit.enabled` and `app.rate-limit.requests-per-minute`. |
| **Logging** | Services use SLF4J at INFO/WARN/ERROR for create/update/delete and failures. |

## Prerequisites

- **JDK 17+**
- **Maven 3.9+** on `PATH`
- **MySQL 8** for the default profile (or use **`local`** profile with embedded H2)

## Configuration

Key settings in `src/main/resources/application.properties`:

| Property | Purpose |
|----------|---------|
| `spring.datasource.*` | JDBC URL and credentials |
| `app.security.jwt.enabled` | `true` = JWT; `false` = HTTP Basic |
| `app.security.jwt.secret` | HS256 secret (long random value in production) |
| `app.security.jwt.expiration-ms` | Token lifetime |
| `app.rate-limit.enabled` | Enable API rate limiting |
| `app.rate-limit.requests-per-minute` | Threshold per IP per minute |

## Run

1. Create the database (optional if the server allows auto-create):

   ```sql
   CREATE DATABASE finance_dashboard CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. Adjust `application.properties` credentials if needed.

3. **MySQL**

   ```bash
   mvn spring-boot:run
   ```

4. **H2 (no MySQL)**

   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=local
   ```

5. **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)  
   OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## Docker

Build the JAR locally, then build the image:

```bash
mvn -DskipTests package
docker build -t finance-dashboard-backend .
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/finance_dashboard \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=root \
  finance-dashboard-backend
```

Override any `spring.*` or `app.*` property via environment variables (relaxed binding).

## Sample users

When the `users` table is empty on startup, sample accounts are created:

| Email | Password | Role |
|-------|----------|------|
| `admin@example.com` | `Admin123!` | ADMIN |
| `analyst@example.com` | `Analyst123!` | ANALYST |
| `viewer@example.com` | `Viewer123!` | VIEWER |

Change passwords in production.

## Tests

```bash
mvn test
```

Uses the `test` profile (H2, JWT enabled, **rate limiting disabled**). Includes **unit tests** (service layer with mocks) and **integration / MockMvc** tests for CRUD, validation, roles, and soft delete.

## Project layout

```
com.financedashboard
├── config          # Security, OpenAPI, JPA auditing, cache, rate limit, sample data
├── controller      # REST + @PreAuthorize + OpenAPI
├── dto             # Request/response + validation
├── exception       # Global handler + ErrorResponseDto
├── mapper          # Entity ↔ DTO mapping
├── model           # Entities (auditable base, soft delete)
├── repository      # JPA + specifications
├── security        # JWT, UserDetails, auditor, filter
└── service         # Business logic, logging, cache eviction
```

## License

Sample application code for the Finance Dashboard System.
