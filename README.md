<div align="center">

# DevConnect API

**A REST API for developers, their skills, and the projects they build together.**

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-4169E1?logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven%20Wrapper-C71A36?logo=apachemaven&logoColor=white)
![Tests](https://img.shields.io/badge/Tests-1%20passed-brightgreen)
![Smoke tests](https://img.shields.io/badge/Smoke%20tests-28%20passed-brightgreen)

[Quick Start](#quick-start) · [API Reference](#api-endpoints) · [Architecture](#architecture) · [Testing](#testing) · [Documentation](#documentation)

</div>

---

## Overview

DevConnect is a Spring Boot service that manages **developers**, their **skills**, and the
**projects** they own or join. It exposes a versioned REST API backed by PostgreSQL, with
request validation, consistent error responses, and DTO-based contracts that never leak
JPA entities.

The implementation completes the instructor's Group B starter in place. The original
package structure, entities, and relationships are retained; the controller, service,
repository, and DTO layers were completed rather than replaced.

### Capabilities

| Module | Operations |
|---|---|
| **Developers** | Create, list, get by ID, full replace (`PUT`), partial update (`PATCH`), search by skill |
| **Projects** | Create, list, get by ID, full replace (`PUT`), partial update (`PATCH`), search by skill, list by developer |
| **Skills** | List and create the skill IDs referenced by developers and projects |
| **Platform** | Bean Validation, duplicate detection (`409`), not-found handling (`404`), PostgreSQL persistence |

Data survives application restarts; there are no in-memory stores and no hardcoded
business records.

---

## Tech Stack

| Component | Choice |
|---|---|
| Language | Java 17 (compiled with a newer installed JDK) |
| Framework | Spring Boot 4.1.2 — Spring Web MVC |
| Persistence | Spring Data JPA + Hibernate |
| Database | PostgreSQL |
| Validation | Jakarta Bean Validation |
| Build | Maven Wrapper (`mvnw` / `mvnw.cmd`) |
| Tests | JUnit 5 + Spring Boot Test |

---

## Quick Start

### Prerequisites

- JDK 17 or newer (`java -version`)
- PostgreSQL 14+ running on `localhost:5432`
- No local Maven installation required — the Maven Wrapper is included

### 1. Create the database

Connect as a PostgreSQL administrator:

```bash
psql -U postgres -d postgres
```

Create a dedicated role and database. Choose your own password:

```sql
CREATE ROLE devconnect_b LOGIN PASSWORD 'your-local-password';
CREATE DATABASE "devconnectB" OWNER devconnect_b;
\q
```

> The database name is quoted because the configuration uses the mixed-case name
> `devconnectB`. Without quotes it is stored as `devconnectb`.

### 2. Configure credentials

Credentials are supplied through environment variables and are never committed.

| Variable | Required | Default |
|---|---|---|
| `DB_PASSWORD` | **Yes** | empty (startup fails without it) |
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

```bat
:: Windows Command Prompt
set DB_PASSWORD=your-local-password
```

In an IDE, add `DB_PASSWORD` to the run configuration's environment variables. Do not
edit a committed properties file. A local `application-local.properties` is already
ignored by Git.

### 3. Build and run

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

> `clean package` runs the Spring context test and needs database access, so set
> `DB_PASSWORD` before building.

The packaged jar can also be started directly:

```bash
java -jar target/DevConnect-0.0.1-SNAPSHOT.jar
```

### 4. Verify

```bash
curl http://localhost:8080/health
curl http://localhost:8080/api/v1/status
```

Create a skill, then a developer:

```bash
curl -X POST http://localhost:8080/api/v1/skills \
  -H 'Content-Type: application/json' \
  -d '{"name":"Java","category":"Programming Language"}'

curl -X POST http://localhost:8080/api/v1/developers \
  -H 'Content-Type: application/json' \
  -d '{"name":"Aarav Sharma","email":"aarav@example.com",
       "phoneNumber":"+91 98765 43210","bio":"Backend developer.",
       "yearsOfExperience":3,"skillIds":[1]}'
```

Optional reference data can be seeded after the first startup:

```bash
psql -h localhost -U devconnect_b -d devconnectB -f database/seed.sql
```

### PostgreSQL installation

<details>
<summary><strong>Windows</strong></summary>

1. Install PostgreSQL from <https://www.postgresql.org/download/windows/>.
2. Start the service from **Services**, or from an elevated Command Prompt:
   ```bat
   net start postgresql-x64-18
   ```
3. Verify connectivity:
   ```bat
   "C:\Program Files\PostgreSQL\18\bin\pg_isready" -h localhost -p 5432
   ```
   Add the `bin` directory to `PATH` to use `psql` directly.

</details>

<details>
<summary><strong>macOS (Homebrew)</strong></summary>

```bash
brew install postgresql@18
brew services start postgresql@18
pg_isready -h localhost -p 5432
```

</details>

<details>
<summary><strong>Linux (Debian/Ubuntu)</strong></summary>

```bash
sudo apt install postgresql
sudo systemctl start postgresql
pg_isready -h localhost -p 5432
```

</details>

---

## API Endpoints

Base URL: `http://localhost:8080` · Content type: `application/json`

<details open>
<summary><strong>Developers</strong> — <code>/api/v1/developers</code></summary>

| Method | Path | Description | Success |
|---|---|---|---|
| `POST` | `/api/v1/developers` | Create a developer | `201` + `Location` |
| `GET` | `/api/v1/developers` | List developers | `200` |
| `GET` | `/api/v1/developers/{id}` | Get a developer by ID | `200` |
| `PUT` | `/api/v1/developers/{id}` | Replace a developer | `200` |
| `PATCH` | `/api/v1/developers/{id}` | Partially update a developer | `200` |
| `GET` | `/api/v1/developers/search?skill=Java` | Search by skill (case-insensitive) | `200` |

</details>

<details open>
<summary><strong>Projects</strong> — <code>/api/v1/projects</code></summary>

| Method | Path | Description | Success |
|---|---|---|---|
| `POST` | `/api/v1/projects` | Create a project | `201` + `Location` |
| `GET` | `/api/v1/projects` | List projects | `200` |
| `GET` | `/api/v1/projects/{id}` | Get a project by ID | `200` |
| `PUT` | `/api/v1/projects/{id}` | Replace a project | `200` |
| `PATCH` | `/api/v1/projects/{id}` | Partially update a project | `200` |
| `GET` | `/api/v1/projects/search?skill=Spring%20Boot` | Search by skill (case-insensitive) | `200` |
| `GET` | `/api/v1/projects/developer/{developerId}` | Projects owned by or joined by a developer | `200` |

</details>

<details open>
<summary><strong>Skills and service status</strong></summary>

| Method | Path | Description | Success |
|---|---|---|---|
| `GET` | `/api/v1/skills` | List skills | `200` |
| `POST` | `/api/v1/skills` | Create a skill | `201` + `Location` |
| `GET` | `/health` | Liveness check | `200` |
| `GET` | `/api/v1/status` | Service metadata | `200` |

</details>

Empty collections return `200` with `[]` (not `204`), so clients can distinguish an
empty result from a missing response body. Full request and response examples are in
**[docs/API.md](docs/API.md)**.

---

## Request and Response Conventions

### Server-controlled fields

`developerId`, `projectId`, `createdAt`, and `updatedAt` are never accepted as input.
They are absent from request DTOs, so client-supplied values are ignored. IDs are
database-generated and timestamps are set by JPA lifecycle callbacks.

### Relationships

Relationships are expressed as IDs in requests and as bounded summaries in responses.
No response contains a raw JPA entity or a recursive object graph.

| Relationship | Request | Response |
|---|---|---|
| Developer → skills | `"skillIds": [1, 2]` | `"skills": [{ "skillId", "name", "category" }]` |
| Project → owner | `"ownerId": 1` | `"owner": { "developerId", "name" }` |
| Project → skills | `"skillIds": [1, 2]` | `"skills": [{ "skillId", "name", "category" }]` |
| Project → members | Read-only in this API | `"members": [{ "projectMemberId", "developer", "memberRole", "joinedAt" }]` |

Unknown skill IDs return `400`; a missing owner returns `404`.

### PUT vs PATCH

**`PUT`** replaces all mutable fields. Required fields must be present; omitted optional
fields (`city`, `githubUrl`, `linkedInUrl`, `skillIds`) are cleared.

**`PATCH`** changes only the fields present in the request body. The PATCH DTOs record
which setters were invoked, which distinguishes an omitted field from an explicit `null`.

| Request body | Result |
|---|---|
| Field omitted | Existing value preserved |
| `"city": null` | Nullable field cleared |
| `"city": "Mumbai"` | Field updated |
| `"name": null` (developer) / `"title": null` (project) | `400` — required field cannot be cleared |
| `"skillIds": null` or `[]` | All skills cleared |
| `{}` | No change; `200` with the unchanged resource |

A project's owner is fixed at creation and ignored in `PUT`/`PATCH` bodies. Ownership
transfer is outside the scope of this API.

---

## Error Handling

All errors share a single JSON shape:

```json
{
  "timestamp": "2026-12-13T00:19:07.951070",
  "status": 404,
  "error": "Not Found",
  "message": "Developer with id 999 was not found",
  "path": "/api/v1/developers/999"
}
```

Validation failures additionally include a `fieldErrors` object:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed. See fieldErrors for details.",
  "path": "/api/v1/developers",
  "fieldErrors": {
    "email": "Email is required and must not be blank",
    "name": "Name must be between 2 and 100 characters"
  }
}
```

| Status | Meaning |
|---|---|
| `200 OK` | Successful read, replace, or partial update |
| `201 Created` | Resource created; `Location` header points to it |
| `400 Bad Request` | Validation failure, malformed JSON, invalid enum, unknown skill, invalid path variable |
| `404 Not Found` | Unknown developer, project, or path |
| `405 Method Not Allowed` | Unsupported HTTP method |
| `409 Conflict` | Duplicate email, phone, GitHub, LinkedIn, or skill name |
| `500 Internal Server Error` | Unexpected failure; details only in server logs |

---

## Architecture

```text
HTTP request
    │
    ▼
Controller            @RestController · @Valid · status codes · Location header
    │  request DTO
    ▼
Service interface     DeveloperService · ProjectService · SkillService
    │
    ▼
Service implementation    business rules · duplicate checks · transactions · DTO mapping
    │
    ▼
Repository            Spring Data JPA · derived queries · JPQL
    │
    ▼
PostgreSQL            developers · skills · projects · project_members
                      developer_skills · project_skills
```

### Data model

```text
Developer 1 ──── * Project            Project.owner
Developer 1 ──── * ProjectMember      ProjectMember.developer
Project   1 ──── * ProjectMember      ProjectMember.project
Developer * ──── * Skill              developer_skills
Project   * ──── * Skill              project_skills
```

`Project.skills` (`project_skills`) was added because the starter had no project-to-skill
relationship and project skill search was required. Existing relationships are unchanged.

### Package layout

<details>
<summary>Show source tree</summary>

```text
src/main/java/com/devconnect/DevConnect/
├── controller/
│   ├── DeveloperController.java
│   ├── HealthController.java
│   ├── ProjectController.java
│   └── SkillController.java
├── dto/
│   ├── developer/
│   │   ├── CreateDeveloperRequestDTO.java
│   │   ├── UpdateDeveloperRequestDTO.java
│   │   ├── PatchDeveloperRequestDTO.java
│   │   ├── DeveloperResponseDTO.java
│   │   └── DeveloperSummaryDTO.java
│   ├── project/
│   │   ├── CreateProjectRequestDTO.java
│   │   ├── UpdateProjectRequestDTO.java
│   │   ├── PatchProjectRequestDTO.java
│   │   ├── ProjectResponseDTO.java
│   │   └── ProjectMemberResponseDTO.java
│   └── skill/
│       ├── CreateSkillRequestDTO.java
│       └── SkillResponseDTO.java
├── exception/
│   ├── DuplicateResourceException.java
│   ├── ErrorResponse.java
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
├── model/
│   ├── Developer.java
│   ├── MemberRole.java
│   ├── Project.java
│   ├── ProjectMember.java
│   ├── ProjectStatus.java
│   └── Skill.java
├── repository/
│   ├── DeveloperRepository.java
│   ├── ProjectRepository.java
│   └── SkillRepository.java
└── service/
    ├── DeveloperService.java
    ├── ProjectService.java
    ├── SkillService.java
    └── Impl/
        ├── DeveloperServiceImpl.java
        ├── ProjectServiceImpl.java
        └── SkillServiceImpl.java
```

</details>

---

## Testing

| Check | Result |
|---|---|
| `./mvnw clean package` | **BUILD SUCCESS** — 1 test, 0 failures |
| Endpoint checks against PostgreSQL | **PASS** — all Developer and Project endpoints |
| Duplicate, unknown-ID, validation, malformed-JSON, method-not-allowed | **PASS** |
| Persistence after application restart | **PASS** |
| `scripts/smoke-test.sh` | **PASS** — 28 checks |
| Postman collection via Newman | **PASS** — 38 requests, 93 assertions, 0 failures |

Run the curl smoke test with the application running:

```bash
./scripts/smoke-test.sh
```

The complete checklist and recorded results are in **[docs/TESTING.md](docs/TESTING.md)**.
The submission summary is in **[docs/REPORT.md](docs/REPORT.md)**.

### Postman

Import both files into Postman, select the **DevConnect Local** environment, and run the
collection with the Collection Runner:

- [`postman/DevConnect-API.postman_collection.json`](postman/DevConnect-API.postman_collection.json)
- [`postman/DevConnect-Local.postman_environment.json`](postman/DevConnect-Local.postman_environment.json)

The requests are ordered — setup, developers, then projects — and share generated IDs
through collection variables. Assertions cover status codes, PATCH preservation,
server-controlled fields, duplicates, and unknown IDs.

---

## Design Decisions and Scope

| Decision | Rationale |
|---|---|
| Starter architecture retained | Assignment requires completing the existing project, not replacing it |
| `Project.skills` relationship added | Required for project skill search; existing relationships untouched |
| Skill read/create endpoints added | Developer and project requests depend on skill IDs |
| Empty lists return `200 []` | Lets clients distinguish an empty result from no content |
| No delete endpoints | Not part of the required modules |
| No project-member write endpoints | Membership is read in responses and used by the by-developer query |
| No ownership transfer | Owner is fixed at project creation |
| No authentication, pagination, or sorting | Outside the assignment scope |
| No hardcoded business data | PostgreSQL is the only persistence store |

---

## Documentation

| Document | Contents |
|---|---|
| [docs/API.md](docs/API.md) | Endpoint reference with request/response examples and PATCH semantics |
| [docs/TESTING.md](docs/TESTING.md) | Test checklist, commands, and recorded results |
| [docs/REPORT.md](docs/REPORT.md) | LAB 01 submission report (PASS / NOT TESTED) |

---

## Project Details

| | |
|---|---|
| Assignment | LAB 01 — Complete the DevConnect API (Group B) |
| Author | **Kannuru Erimiya** ([@erimiya6](https://github.com/erimiya6)) |
| Starter repository | [ayushsharmasst/DevConnectGroupB](https://github.com/ayushsharmasst/DevConnectGroupB) |
| Repository | [erimiya6/DevConnect](https://github.com/erimiya6/DevConnect) |
| Default branch | `main` |
| IDE | Antigravity (Windows) |

The instructor's starter repository was cloned locally only. No commit was pushed to it,
and this repository uses its own git history.
