# DevConnect API

A Spring Boot REST API for managing developers, their skills, and the projects they own or join.

**Group:** B

## Overview

DevConnect exposes versioned REST endpoints backed by PostgreSQL. Controllers exchange DTOs only; JPA entities stay in the service layer. Data is persisted in PostgreSQL and survives restarts — there are no in-memory stores or hardcoded business records.

| Module | Operations |
|---|---|
| Developers | Create, list, get by ID, `PUT`, `PATCH`, search by skill |
| Projects | Create, list, get by ID, `PUT`, `PATCH`, search by skill, list by developer |
| Skills | List and create skills (supporting resource) |

**Stack:** Java 17 · Spring Boot 4.1.2 · Spring Web MVC · Spring Data JPA/Hibernate · PostgreSQL · Maven Wrapper

## Quick Start

**Prerequisites:** JDK 17+ and PostgreSQL 14+ running on `localhost:5432` (start it via your OS service, Homebrew, or systemd).

### 1. Create the database

```bash
psql -U postgres -d postgres
```

```sql
CREATE ROLE devconnect_b LOGIN PASSWORD 'your-local-password';
CREATE DATABASE "devconnectB" OWNER devconnect_b;
```

The name is quoted because the configuration uses mixed-case `devconnectB`.

### 2. Configure credentials

Passwords are never committed; they are supplied by environment variable.

| Variable | Required | Default |
|---|---|---|
| `DB_PASSWORD` | Yes | — |
| `DB_USERNAME` | No | `devconnect_b` |
| `DB_URL` | No | `jdbc:postgresql://localhost:5432/devconnectB` |
| `SERVER_PORT` | No | `8080` |

```bash
# macOS / Linux
export DB_PASSWORD='your-local-password'
```

```powershell
# Windows PowerShell
$env:DB_PASSWORD = "your-local-password"
```

### 3. Build and run

Set `DB_PASSWORD` **before** building — the tests connect to PostgreSQL.

```bash
# macOS / Linux
./mvnw clean package
./mvnw spring-boot:run
```

```bat
:: Windows
mvnw.cmd clean package
mvnw.cmd spring-boot:run
```

### 4. Verify

```bash
curl http://localhost:8080/health
curl http://localhost:8080/api/v1/status
```

Optional: after the first startup, seed five reference skills with `psql -h localhost -U devconnect_b -d devconnectB -f database/seed.sql`, or create skills via `POST /api/v1/skills`.

## API Endpoints

Base URL: `http://localhost:8080`

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/v1/developers` | Create developer (`201` + `Location`) |
| `GET` | `/api/v1/developers` | List developers |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID |
| `PUT` | `/api/v1/developers/{id}` | Replace developer |
| `PATCH` | `/api/v1/developers/{id}` | Partially update developer |
| `GET` | `/api/v1/developers/search?skill=Java` | Search developers by skill |
| `POST` | `/api/v1/projects` | Create project (`201` + `Location`) |
| `GET` | `/api/v1/projects` | List projects |
| `GET` | `/api/v1/projects/{id}` | Get project by ID |
| `PUT` | `/api/v1/projects/{id}` | Replace project |
| `PATCH` | `/api/v1/projects/{id}` | Partially update project |
| `GET` | `/api/v1/projects/search?skill=Spring%20Boot` | Search projects by skill |
| `GET` | `/api/v1/projects/developer/{developerId}` | Projects owned by or joined by a developer |
| `GET` / `POST` | `/api/v1/skills` | List / create skills |
| `GET` | `/health`, `/api/v1/status` | Service checks |

Skill search is a case-insensitive exact match on skill name. Lists return `200` with `[]` when empty. Full examples: [docs/API.md](docs/API.md).

## Request and Response Fields

**Developer** — required: `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`; optional: `city`, `githubUrl`, `linkedInUrl`, `skillIds`.
**Project** — required on create: `title`, `description`, `status` (`OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`), `ownerId`; optional: `skillIds`.
**Responses** add the server-generated `developerId`/`projectId` and `createdAt`/`updatedAt`, plus bounded summaries (developer `skills`, project `owner`, `members`, `skills`). IDs and timestamps are never accepted as input.

### PUT vs PATCH

`PUT` replaces all mutable fields; omitted optional fields are cleared. `PATCH` changes only the fields present in the body:

| Body | Result |
|---|---|
| Field omitted | Unchanged |
| `"city": null` | Nullable field cleared |
| `"name": null` / `"title": null` | `400` — required field cannot be cleared |
| `"skillIds": []` or `null` | Skills cleared |

A project's owner is fixed at creation; `ownerId` is ignored in `PUT`/`PATCH`.

### Errors

```json
{
  "timestamp": "2026-12-13T00:19:07.951070",
  "status": 404,
  "error": "Not Found",
  "message": "Developer with id 999 was not found",
  "path": "/api/v1/developers/999"
}
```

`200` success · `201` created · `400` validation/unknown skill · `404` not found · `405` method not allowed · `409` duplicate email/phone/GitHub/LinkedIn/skill · `500` unexpected error.

## Architecture

`Controller → Service → Repository → PostgreSQL`, with DTO mapping in the service layer. Repositories use derived queries for simple lookups and JPQL with parameter binding for skill searches and the by-developer lookup (`DISTINCT` avoids duplicates from collection joins). The starter's packages, entities, and relationships are retained; `Project.skills` (`project_skills`) was added because the starter had no project-to-skill relationship.

## Testing

| Check | Result |
|---|---|
| `./mvnw clean package` | BUILD SUCCESS (1 test passed) |
| All Developer and Project endpoints | PASS |
| Duplicates, unknown IDs, validation | PASS |
| Persistence after restart | PASS |
| `scripts/smoke-test.sh` | PASS (28 checks) |
| Postman collection (Newman) | PASS (38 requests, 93 assertions) |

Run the smoke test with the app running: `./scripts/smoke-test.sh`. Details: [docs/TESTING.md](docs/TESTING.md).

**Postman:** import `postman/DevConnect-API.postman_collection.json` with the `DevConnect-Local` environment and run it in order.

## Scope and Documentation

No required endpoint is incomplete. Out of scope (by design): delete endpoints, project-member write endpoints, ownership transfer, authentication, pagination. See [docs/REPORT.md](docs/REPORT.md) for the submission report.

| Document | Contents |
|---|---|
| [docs/API.md](docs/API.md) | Endpoint reference and PATCH semantics |
| [docs/TESTING.md](docs/TESTING.md) | Test checklist and recorded results |
| [docs/REPORT.md](docs/REPORT.md) | LAB 01 submission report |
