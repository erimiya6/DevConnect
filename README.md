# DevConnect API — LAB 01 (GROUP B)

A Spring Boot REST API for developers, their skills and the projects they own or join.
Built by completing the instructor's Group B starter repository without replacing its
architecture, entities or relationships.

| Item | Details |
|---|---|
| Student | **Kannuru Erimiya** |
| GitHub username | [erimiya6](https://github.com/erimiya6) |
| Assigned group | **GROUP B** |
| Starter repository | [ayushsharmasst/DevConnectGroupB](https://github.com/ayushsharmasst/DevConnectGroupB) |
| Submission repository | [erimiya6/DevConnect](https://github.com/erimiya6/DevConnect) |
| IDE | Antigravity |
| Primary local OS | Windows (commands for Windows, macOS and Linux are included) |

---

## 1. What the API does

- **Developers** — create, list, get by ID, full replace (`PUT`), partial update (`PATCH`),
  and case-insensitive search by skill.
- **Projects** — create, list, get by ID, full replace (`PUT`), partial update (`PATCH`),
  case-insensitive search by required skill, and list all projects owned by or joined by a
  developer.
- **Skills** — a small supporting resource so skill IDs referenced by developers/projects
  can be created and listed.
- **Validation & errors** — Bean Validation, duplicate handling (`409`), not-found handling
  (`404`) and one consistent JSON error shape.
- **PostgreSQL persistence** — data survives application restarts. No in-memory stores.

All controllers exchange **DTOs only**; JPA entities never leave the service layer.

---

## 2. Technology stack

| Component | Version / choice |
|---|---|
| Language level | Java 17 (`java.version=17` in `pom.xml`) |
| Framework | Spring Boot 4.1.2 |
| Web | Spring Web MVC (`spring-boot-starter-webmvc`) |
| Persistence | Spring Data JPA + Hibernate |
| Database | PostgreSQL |
| Validation | Jakarta Bean Validation (`spring-boot-starter-validation`) |
| Build | Maven Wrapper (`mvnw` / `mvnw.cmd`) |
| Tests | Spring Boot test starter + JUnit 5 |

> The project is set to Java 17 language level. It was built and executed here with a
> newer installed JDK; no Java 18+ language features are required.

---

## 3. Architecture

```
HTTP request
    │
    ▼
Controller            @RestController, @Valid, HTTP status + Location header
    │  request DTO
    ▼
Service interface     DeveloperService / ProjectService / SkillService
    │
    ▼
Service implementation
    │  business rules, duplicate checks, transactions, entity → DTO mapping
    ▼
Repository            Spring Data JPA interfaces
    │  derived queries + custom JPQL
    ▼
PostgreSQL            developers, skills, projects, project_members,
                      developer_skills, project_skills
```

Package layout (existing starter structure retained):

```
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

### Entity relationships (preserved from the starter)

```
Developer 1 ──── * Project            (Project.owner)
Developer 1 ──── * ProjectMember      (ProjectMember.developer)
Project   1 ──── * ProjectMember      (ProjectMember.project)
Developer * ──── * Skill              (developer_skills)
Project   * ──── * Skill              (project_skills — added for project skill search)
```

`Project.skills` was added because the assignment requires **search projects by skills**
and the starter had no project-to-skill relationship. Existing relationships were not
changed.

---

## 4. API endpoints

Base URL: `http://localhost:8080`

| Method | Path | Purpose | Success |
|---|---|---|---|
| `GET` | `/health` | Liveness text | `200` |
| `GET` | `/api/v1/status` | Service metadata | `200` |
| `POST` | `/api/v1/developers` | Create developer | `201` + `Location` |
| `GET` | `/api/v1/developers` | List developers | `200` |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID | `200` |
| `PUT` | `/api/v1/developers/{id}` | Full replacement | `200` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update | `200` |
| `GET` | `/api/v1/developers/search?skill=Java` | Search developers by skill | `200` |
| `POST` | `/api/v1/projects` | Create project | `201` + `Location` |
| `GET` | `/api/v1/projects` | List projects | `200` |
| `GET` | `/api/v1/projects/{id}` | Get project by ID | `200` |
| `PUT` | `/api/v1/projects/{id}` | Full replacement | `200` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update | `200` |
| `GET` | `/api/v1/projects/search?skill=Spring%20Boot` | Search projects by skill | `200` |
| `GET` | `/api/v1/projects/developer/{developerId}` | Projects owned by/joined by developer | `200` |
| `GET` | `/api/v1/skills` | List skills (supporting) | `200` |
| `POST` | `/api/v1/skills` | Create skill (supporting) | `201` + `Location` |

Full request/response examples: **[docs/API.md](docs/API.md)**.
Actual test results: **[docs/TESTING.md](docs/TESTING.md)**.

Lists always return `200` with a JSON array, including `[]` when no records match.
They do not return `204`, so clients can distinguish "empty result" from "no response body".

---

## 5. Database setup (PostgreSQL)

### 5.1 Install and start PostgreSQL

**Windows**

1. Install PostgreSQL from <https://www.postgresql.org/download/windows/> (or use an
   existing installation). Remember the password chosen for the `postgres` user.
2. Start the service:
   - Open **Services** → start the PostgreSQL service, **or**
   - Run in an elevated Command Prompt (service name may differ by version):
     ```bat
     net start postgresql-x64-18
     ```
3. Check that it accepts connections:
   ```bat
   "C:\Program Files\PostgreSQL\18\bin\pg_isready" -h localhost -p 5432
   ```
   Add `C:\Program Files\PostgreSQL\18\bin` to `PATH` to use `psql` directly.

**macOS (Homebrew)**

```bash
brew install postgresql@18
brew services start postgresql@18
pg_isready -h localhost -p 5432
```

**Linux (Debian/Ubuntu)**

```bash
sudo apt install postgresql
sudo systemctl start postgresql
pg_isready -h localhost -p 5432
```

### 5.2 Create the role and database

Open `psql` as a PostgreSQL administrator:

```bash
psql -U postgres -d postgres
```

Then run (choose your own strong password):

```sql
CREATE ROLE devconnect_b LOGIN PASSWORD 'your-local-password';
CREATE DATABASE "devconnectB" OWNER devconnect_b;
\q
```

> **Important:** the database name is quoted because the starter configuration uses the
> mixed-case name `devconnectB`. Without quotes PostgreSQL stores it as `devconnectb`.

Verify:

```bash
psql -h localhost -U devconnect_b -d devconnectB -c "SELECT current_database(), current_user;"
```

### 5.3 Configure credentials — never commit them

`src/main/resources/application.properties` reads the following environment variables:

| Variable | Required | Default |
|---|---|---|
| `DB_URL` | No | `jdbc:postgresql://localhost:5432/devconnectB` |
| `DB_USERNAME` | No | `devconnect_b` |
| `DB_PASSWORD` | **Yes** | empty (connection will fail) |
| `SERVER_PORT` | No | `8080` |

**PowerShell (Windows):**

```powershell
$env:DB_PASSWORD = "your-local-password"
# optional overrides
$env:DB_USERNAME = "devconnect_b"
$env:DB_URL = "jdbc:postgresql://localhost:5432/devconnectB"
```

**Command Prompt (Windows):**

```bat
set DB_PASSWORD=your-local-password
```

**macOS / Linux:**

```bash
export DB_PASSWORD='your-local-password'
```

In Antigravity/IntelliJ, add `DB_PASSWORD` to the **Run Configuration → Environment
variables** instead of editing a committed file.

If you prefer a local file, create `application-local.properties` (already ignored by
`.gitignore`) and start with `--spring.profiles.active=local`; never commit it.

### 5.4 Create tables

Hibernate creates/updates the schema at startup because
`spring.jpa.hibernate.ddl-auto=update`.

Tables created:

- `developers`
- `skills`
- `projects`
- `project_members`
- `developer_skills` (join table)
- `project_skills` (join table)

### 5.5 Optional reference skills

Start the application once so the tables exist, then seed the five demo skills:

```bash
psql -h localhost -U devconnect_b -d devconnectB -f database/seed.sql
```

Or create skills through the API:

```bash
curl -X POST http://localhost:8080/api/v1/skills \
  -H "Content-Type: application/json" \
  -d '{"name":"Java","category":"Programming Language"}'
```

Seeding is optional. The application contains **no hardcoded developer/project data**;
all business data is read from PostgreSQL.

---

## 6. Build and run

### Windows

```bat
set DB_PASSWORD=your-local-password
mvnw.cmd clean package
mvnw.cmd spring-boot:run
```

### macOS / Linux

```bash
export DB_PASSWORD='your-local-password'
./mvnw clean package
./mvnw spring-boot:run
```

> `clean package` runs `DevConnectApplicationTests`, which starts the Spring context and
> connects to PostgreSQL. Set `DB_PASSWORD` **before** running the build, not only before
> starting the app.

The packaged jar can also be run directly:

```bash
java -jar target/DevConnect-0.0.1-SNAPSHOT.jar
```

Check the application:

```bash
curl http://localhost:8080/health
curl http://localhost:8080/api/v1/status
```

---

## 7. DTO rules

### Server-controlled fields

`developerId`, `projectId`, `createdAt`, `updatedAt` are **never accepted as input**.
They are absent from request DTOs, so even if a client sends them they are ignored.
IDs are generated by the database and timestamps are set by JPA lifecycle callbacks.

### Relationships use IDs or bounded summaries

| Relationship | In requests | In responses |
|---|---|---|
| Developer → skills | `skillIds: [1, 2]` | `skills: [{skillId,name,category}]` |
| Project → owner | `ownerId: 1` | `owner: {developerId,name}` |
| Project → skills | `skillIds: [1, 2]` | `skills: [{skillId,name,category}]` |
| Project → members | not modified by this API | `members: [{projectMemberId,developer,memberRole,joinedAt}]` |

No response contains raw JPA entities or recursive object graphs.

### PUT vs PATCH

**PUT** is a full replacement of the mutable fields. Required fields must be sent.
Omitted optional fields (`city`, `githubUrl`, `linkedInUrl`, `skillIds` for developers;
`skillIds` for projects) are cleared.

**PATCH** changes only the fields that are present in the JSON body.

| JSON sent | Result |
|---|---|
| Field omitted | Existing value is preserved |
| `"city": null` | Clears the nullable field |
| `"city": "Mumbai"` | Updates the field |
| `"name": null` (developer) | `400 Bad Request` — required field cannot be cleared |
| `"title": null` (project) | `400 Bad Request` — required field cannot be cleared |
| `"skillIds": null` or `[]` | Clears all skills |
| `{}` | No change; `200` with the unchanged resource |

The PATCH DTOs record which setters were called, which is how the service distinguishes
**omitted** from **explicitly null**.

### Ownership

A project's owner is set at creation and cannot be changed through `PUT` or `PATCH`.
Ownership transfer is outside the required scope. Any `ownerId` sent to project
`PUT`/`PATCH` is ignored.

---

## 8. Error responses

Every error uses this shape:

```json
{
  "timestamp": "2026-12-13T00:19:07.951070",
  "status": 404,
  "error": "Not Found",
  "message": "Developer with id 999 was not found",
  "path": "/api/v1/developers/999"
}
```

Validation errors also include `fieldErrors`:

```json
{
  "timestamp": "2026-12-13T00:19:03.497616",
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

| Status | When |
|---|---|
| `200 OK` | Successful GET/PUT/PATCH |
| `201 Created` | Successful POST (with `Location` header) |
| `400 Bad Request` | Validation failure, malformed JSON, invalid enum, unknown skill ID, invalid path variable |
| `404 Not Found` | Unknown developer/project/developer ID, unknown path |
| `405 Method Not Allowed` | Unsupported HTTP method |
| `409 Conflict` | Duplicate email, phone, GitHub, LinkedIn or skill name |
| `500 Internal Server Error` | Unexpected failure (details only in server logs) |

---

## 9. Testing

See **[docs/TESTING.md](docs/TESTING.md)** for the full checklist and actual results.

A curl-based smoke test is included. With the application running and the reference skills
seeded, run:

```bash
./scripts/smoke-test.sh          # macOS / Linux
```

```bat
bash scripts/smoke-test.sh       # Windows via Git Bash
```

It exercises health, skills, every developer and project endpoint, PATCH null handling,
duplicate and unknown-ID errors, and prints a pass/fail summary (about 30 checks).

Summary of what was executed:

- `./mvnw clean package` → **BUILD SUCCESS**; context test passed (1 run, 0 failures).
- Every required Developer and Project endpoint exercised with `curl` against the running
  application and PostgreSQL.
- Duplicate, unknown-ID, validation, malformed-JSON and method-not-allowed cases verified.
- Data verified in PostgreSQL, then the application was stopped and restarted; all records
  and relationships were still returned.
- The Postman collection was executed end-to-end with Newman: **38 requests, 93 assertions,
  0 failures**.

---

## 10. Postman collection

Import both files into Postman:

- `postman/DevConnect-API.postman_collection.json`
- `postman/DevConnect-Local.postman_environment.json`

Select the **DevConnect Local** environment, make sure the app is running, and run the
collection with the Collection Runner. Requests are ordered:

1. `00 - Setup` resolves skill IDs (run `database/seed.sql` first).
2. `01 - Developers` creates, lists, reads, replaces and patches developers.
3. `02 - Projects` creates, lists, reads, replaces, patches and searches projects.

The collection stores generated IDs in collection variables, so requests work together.
It also asserts status codes and key response fields, including PATCH preservation,
server-controlled IDs, duplicates and unknown IDs. It was executed with Newman during
testing (38 requests, 93 assertions, 0 failures).

---

## 11. Design decisions and scope

- **Architecture retained** — same packages, entities and relationships as the starter;
  controllers/services/repositories/DTOs completed rather than replaced.
- **Project skills relationship added** — necessary for the required project skill search.
- **Skill endpoints added as support** — the assignment's Developer/Project requests need
  skill IDs, so a small read/create Skills resource makes the API usable end-to-end.
- **Lists return `200 []`** instead of the starter's `204 No Content`.
- **No delete endpoints** — deletion was not part of the required modules.
- **No project-member write endpoints** — the existing `ProjectMember` relationship is read
  in responses and used by the "projects by developer" query; membership rows can be
  created directly in PostgreSQL for demonstration.
- **No authentication, pagination or sorting parameters** — outside the assignment scope.
- **No hardcoded business data** — PostgreSQL is the only persistence store.

---

## 12. Submission

- Repository: <https://github.com/erimiya6/DevConnect>
- Default branch: `main`
- The instructor's starter repository was cloned locally only; no push was made to it.
