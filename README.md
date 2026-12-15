# DevConnect API

Spring Boot REST API for developers, their skills, and their projects, persisted in PostgreSQL.

**Group:** B

## Endpoints

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/v1/developers` | Create developer |
| `GET` | `/api/v1/developers` | List developers |
| `GET` | `/api/v1/developers/{id}` | Get developer |
| `PUT` | `/api/v1/developers/{id}` | Replace developer |
| `PATCH` | `/api/v1/developers/{id}` | Partially update developer |
| `GET` | `/api/v1/developers/search?skill=Java` | Search by skill |
| `POST` | `/api/v1/projects` | Create project |
| `GET` | `/api/v1/projects` | List projects |
| `GET` | `/api/v1/projects/{id}` | Get project |
| `PUT` | `/api/v1/projects/{id}` | Replace project |
| `PATCH` | `/api/v1/projects/{id}` | Partially update project |
| `GET` | `/api/v1/projects/search?skill=Spring%20Boot` | Search by skill |
| `GET` | `/api/v1/projects/developer/{developerId}` | Projects by developer |
| `GET`, `POST` | `/api/v1/skills` | List / create skills |

Creates return `201` with a `Location` header. Empty lists return `200 []`.

## Quick Start

Requires JDK 17+ and PostgreSQL running on `localhost:5432`.

```sql
CREATE ROLE devconnect_b LOGIN PASSWORD 'your-local-password';
CREATE DATABASE "devconnectB" OWNER devconnect_b;
```

Set your password (never committed), then build and run:

- macOS/Linux: `export DB_PASSWORD='your-local-password'`
- Windows: `$env:DB_PASSWORD = "your-local-password"`

```bash
./mvnw clean package
./mvnw spring-boot:run
```

On Windows use `mvnw.cmd`. Optional defaults: `DB_USERNAME=devconnect_b`, `DB_URL=jdbc:postgresql://localhost:5432/devconnectB`, `SERVER_PORT=8080`. Check with `curl http://localhost:8080/health`. Optional reference skills: run `database/seed.sql` once after startup.

## API Notes

- **Developer fields:** required `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`; optional `city`, `githubUrl`, `linkedInUrl`, `skillIds`.
- **Project fields:** required on create `title`, `description`, `status` (`OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`), `ownerId`; optional `skillIds`.
- IDs and timestamps are server-generated. Requests reference skills by `skillIds` and the owner by `ownerId`; responses return bounded summaries only.
- `PUT` replaces all mutable fields (omitted optional fields are cleared). `PATCH` changes only supplied fields; explicit `null` clears nullable fields/`skillIds`, while `null` for a required field returns `400`.
- Project owner is fixed at creation. Errors return `status`, `error`, `message`, and `path` (`400` validation, `404` not found, `409` duplicate, `405` method not allowed).

## Testing

- Maven build passes; all Developer and Project endpoints verified against PostgreSQL.
- Duplicates, unknown IDs, PATCH preservation, skill searches, and restart persistence verified.
- Run `./scripts/smoke-test.sh` (28 checks) or import the collection in `postman/` into Postman.

No required endpoint is incomplete. Delete endpoints, member write endpoints, authentication, and pagination are out of scope.

[API details](docs/API.md) · [Test results](docs/TESTING.md) · [Submission report](docs/REPORT.md)
