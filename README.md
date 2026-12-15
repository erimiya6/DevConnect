# DevConnect API

A Spring Boot REST API for managing developers, their skills, and the projects they own or join.

**Group:** B

## Overview

DevConnect keeps track of who knows what, and what they are building. Each developer has a profile with their skills, and each project has an owner, optional members, a status, and the skills it requires. Clients can create and update these records and search them by skill.

- **Developers** — profiles with contact details, experience, social links, and skills.
- **Projects** — title, description, status, owner, members, and required skills.
- **Search** — find developers or projects by skill, and list every project a developer owns or has joined.
- **Reliable updates** — full replacement with `PUT`, partial updates with `PATCH` that leave untouched fields unchanged.
- **Consistent errors** — validation, duplicates, and missing records return clear JSON errors with the right HTTP status.
- **Persistence** — all data is stored in PostgreSQL and survives restarts.

Controllers exchange DTOs only, so database entities are never exposed in API responses.

## Technology Used

| Area | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.1.2 (Spring Web MVC) |
| Persistence | Spring Data JPA + Hibernate |
| Database | PostgreSQL |
| Validation | Jakarta Bean Validation |
| Build | Maven Wrapper |
| Testing | JUnit 5, curl smoke test, Postman/Newman |

## Quick Start

**Prerequisites:** JDK 17 or newer, and PostgreSQL running on `localhost:5432`.

### 1. Create the database

```bash
psql -U postgres -d postgres
```

```sql
CREATE ROLE devconnect_b LOGIN PASSWORD 'your-local-password';
CREATE DATABASE "devconnectB" OWNER devconnect_b;
```

### 2. Set the database password

Passwords are supplied through the `DB_PASSWORD` environment variable and are never committed.

- macOS/Linux: `export DB_PASSWORD='your-local-password'`
- Windows: `$env:DB_PASSWORD = "your-local-password"`

Optional variables: `DB_USERNAME` (default `devconnect_b`), `DB_URL` (default `jdbc:postgresql://localhost:5432/devconnectB`), `SERVER_PORT` (default `8080`).

### 3. Build and run

Set `DB_PASSWORD` before building, because the tests connect to PostgreSQL.

```bash
./mvnw clean package
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd` instead of `./mvnw`. Verify with `curl http://localhost:8080/health`. After the first startup you can optionally load five reference skills with `database/seed.sql`.

## API Endpoints

Base URL: `http://localhost:8080`. Successful creates return `201` with a `Location` header; empty lists return `200` with `[]`.

### Developers

| Method | Path | What it does |
|---|---|---|
| `POST` | `/api/v1/developers` | Create a developer |
| `GET` | `/api/v1/developers` | List all developers |
| `GET` | `/api/v1/developers/{id}` | Get one developer by ID |
| `PUT` | `/api/v1/developers/{id}` | Replace a developer |
| `PATCH` | `/api/v1/developers/{id}` | Partially update a developer |
| `GET` | `/api/v1/developers/search?skill=Java` | Find developers with a skill |

### Projects

| Method | Path | What it does |
|---|---|---|
| `POST` | `/api/v1/projects` | Create a project |
| `GET` | `/api/v1/projects` | List all projects |
| `GET` | `/api/v1/projects/{id}` | Get one project by ID |
| `PUT` | `/api/v1/projects/{id}` | Replace a project |
| `PATCH` | `/api/v1/projects/{id}` | Partially update a project |
| `GET` | `/api/v1/projects/search?skill=Spring%20Boot` | Find projects requiring a skill |
| `GET` | `/api/v1/projects/developer/{developerId}` | List a developer's projects |

The last endpoint returns projects where the developer is the owner **or** an enrolled member. Skill searches match the skill name exactly, ignoring case.

### Skills and health checks

| Method | Path | What it does |
|---|---|---|
| `GET` | `/api/v1/skills` | List skills |
| `POST` | `/api/v1/skills` | Create a skill |
| `GET` | `/health` | Check the service is running |
| `GET` | `/api/v1/status` | Service information |

## Request and Response Fields

- **Developer:** required — `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`; optional — `city`, `githubUrl`, `linkedInUrl`, `skillIds`.
- **Project:** required on create — `title`, `description`, `status` (`OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`), `ownerId`; optional — `skillIds`.
- **Responses** add server-generated IDs (`developerId`, `projectId`) and timestamps (`createdAt`, `updatedAt`). Clients cannot set these.
- Skills are referenced by ID in requests (`skillIds`) and returned as small summaries. A project's owner is also returned as a summary (`developerId`, `name`), never as a full nested object.

### PUT vs PATCH

`PUT` replaces every mutable field; omitted optional fields are cleared. `PATCH` changes only the fields it includes:

| Request | Result |
|---|---|
| Field omitted | Value stays the same |
| `"city": null` | Nullable field is cleared |
| `"name": null` or `"title": null` | `400` — required fields cannot be cleared |
| `"skillIds": []` | All skills are removed |

A project's owner is set when the project is created and does not change through `PUT` or `PATCH`.

### Errors

Every error returns `timestamp`, `status`, `error`, `message`, and `path`. Common cases: `400` invalid input, `404` record not found, `405` unsupported method, `409` duplicate email/phone/GitHub/LinkedIn/skill. See [docs/API.md](docs/API.md) for examples.

## How It Works

```text
Client → Controller (DTOs) → Service (rules + mapping) → Repository (JPA/JPQL) → PostgreSQL
```

Mapping between DTOs and entities happens in the service layer. Related records are loaded by ID before they are attached, and duplicate checks run before saving. The starter's packages, entities, and relationships were retained; a `Project.skills` relationship was added because projects needed to be searchable by their required skills.

## Testing

| Check | Result |
|---|---|
| Maven build | Pass |
| Developer and Project endpoints | Pass |
| Duplicates, unknown IDs, PATCH behaviour | Pass |
| Data survives an application restart | Pass |
| Smoke test (`scripts/smoke-test.sh`) | Pass — 28 checks |
| Postman collection via Newman | Pass — 38 requests, 93 assertions |

Import `postman/DevConnect-API.postman_collection.json` into Postman (with the included environment) to try the API. Full details are in [docs/TESTING.md](docs/TESTING.md).

## Documentation and Scope

[API details](docs/API.md) · [Test results](docs/TESTING.md) · [Submission report](docs/REPORT.md)

No required endpoint is incomplete. Delete endpoints, project-member write endpoints, authentication, and pagination are outside the scope of this lab.
