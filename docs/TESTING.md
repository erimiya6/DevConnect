# DevConnect API — Testing Checklist and Results

Test date: **2026-12-13**
Tester: **Kannuru Erimiya**

## Test environment

| Item | Value |
|---|---|
| Spring Boot | 4.1.2 |
| Java language level | 17 |
| JDK used to run Maven/tests | OpenJDK 27.0.1.1 (Maven) / Oracle JDK 26.0.1 (shell) |
| Maven | 3.10.2 (Maven Wrapper) |
| PostgreSQL | 18.7 (Homebrew), running on `localhost:5432` |
| Database | `devconnectB` (mixed case, quoted at creation) |
| Application port | 8080 |
| Host OS used for verification | macOS (commands for Windows included in README) |

> Everything marked **PASS** below was executed against the real application and the real
> PostgreSQL database. Nothing was mocked and no in-memory persistence was used.

---

## 1. Build

Command:

```bash
DB_PASSWORD=*** ./mvnw clean package
```

Result:

```
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Check | Result |
|---|---|
| Maven compile | **PASS** |
| Maven test (`DevConnectApplicationTests.contextLoads`) | **PASS** |
| Spring Boot jar packaging | **PASS** |
| Application starts and connects to PostgreSQL | **PASS** |

---

## 2. Schema created by Hibernate

`spring.jpa.hibernate.ddl-auto=update` created:

| Table | Purpose | Result |
|---|---|---|
| `developers` | Developer entity | **PASS** |
| `skills` | Skill entity | **PASS** |
| `projects` | Project entity | **PASS** |
| `project_members` | Membership entity + unique constraint | **PASS** |
| `developer_skills` | Developer ↔ Skill join table | **PASS** |
| `project_skills` | Project ↔ Skill join table (added for project skill search) | **PASS** |

---

## 3. Developer module

Base path: `/api/v1/developers`

| # | Test | Expected | Actual | Result |
|---|---|---|---|---|
| D1 | Create developer with skills | `201`, generated ID, timestamps, skill summaries | `201`, ID `1`, `createdAt`/`updatedAt` present, skills returned | **PASS** |
| D2 | Create ignores client-supplied `developerId` and `createdAt` | Server values used | Sent `developerId: 9999` and year-2000 timestamp; response had ID `1` and current timestamp | **PASS** |
| D3 | Get all developers | `200` array | `200` with both developers | **PASS** |
| D4 | Get developer by ID | `200` | `200` with full DTO | **PASS** |
| D5 | Get unknown developer ID | `404` JSON error | `404` `"Developer with id 999 was not found"` | **PASS** |
| D6 | PUT full replacement | `200`, all mutable fields replaced | `200`, name/bio/city/experience/skills updated | **PASS** |
| D7 | PUT keeps `developerId`/`createdAt`, changes `updatedAt` | Server-controlled | ID and `createdAt` unchanged; `updatedAt` changed | **PASS** |
| D8 | PUT unknown ID | `404` | `404` | **PASS** |
| D9 | PUT duplicate email | `409` | `409` `"Another developer already uses email..."` | **PASS** |
| D10 | PUT omits optional fields | Optional values cleared | `city`, `githubUrl`, `linkedInUrl` → `null`, `skills` → `[]` | **PASS** |
| D11 | PATCH one field | `200`, other fields preserved | PATCH `city` only; name/email/bio/skills unchanged | **PASS** |
| D12 | PATCH explicit `null` on nullable field | Field cleared | `city` became `null` | **PASS** |
| D13 | PATCH explicit `null` on required field | `400` | `400` `"name must not be null or blank..."` | **PASS** |
| D14 | PATCH duplicate email | `409` | `409` | **PASS** |
| D15 | PATCH unknown ID | `404` | `404` | **PASS** |
| D16 | PATCH skills by IDs | `200`, skills replaced | Skills changed to `[Java, Spring Boot]` | **PASS** |
| D17 | Search by skill, case-insensitive | `200` matches | `?skill=java` returned the Java developer | **PASS** |
| D18 | Search multi-word skill | `200` matches | `?skill=Spring%20Boot` returned both developers | **PASS** |
| D19 | Search unknown skill | `200 []` | Empty array | **PASS** |
| D20 | Search missing `skill` parameter | `400` | `400` missing parameter message | **PASS** |
| D21 | Duplicate email on create (case-insensitive) | `409` | `409` for `AARAV@example.com` | **PASS** |
| D22 | Duplicate phone on create | `409` | `409` | **PASS** |
| D23 | Duplicate GitHub on create (case-insensitive) | `409` | `409` for `AARAV-DEV` | **PASS** |
| D24 | Duplicate LinkedIn on create | `409` | `409` | **PASS** |
| D25 | Unknown skill ID on create | `400` | `400` `"Unknown skill id(s): [999]"` | **PASS** |
| D26 | Validation: missing required fields | `400` + `fieldErrors` | `400` with name/email/phone/bio/experience errors | **PASS** |
| D27 | Non-numeric path variable | `400` | `400` `"Invalid value 'abc' for parameter 'id'"` | **PASS** |

---

## 4. Project module

Base path: `/api/v1/projects`

| # | Test | Expected | Actual | Result |
|---|---|---|---|---|
| P1 | Create project with owner and skills | `201`, owner summary, skill summaries, empty members | `201`, owner `{developerId:1,name:...}`, skills returned | **PASS** |
| P2 | Create ignores client-supplied `projectId`/`createdAt` | Server values used | Sent `projectId: 777`; response had ID `1` and current timestamp | **PASS** |
| P3 | Get all projects | `200` array | `200` with both projects | **PASS** |
| P4 | Get project by ID | `200` | `200` with full DTO | **PASS** |
| P5 | Get unknown project ID | `404` | `404` `"Project with id 999 was not found"` | **PASS** |
| P6 | PUT full replacement | `200` | Title, description, status and skills updated | **PASS** |
| P7 | PUT cannot change owner | Owner unchanged | Sent `ownerId: 2`; owner remained developer `1` | **PASS** |
| P8 | PUT unknown project | `404` | `404` | **PASS** |
| P9 | PATCH status only | `200`, title/description/skills preserved | Status changed, all other fields preserved | **PASS** |
| P10 | PATCH explicit `null` on required title | `400` | `400` `"title must not be null or blank..."` | **PASS** |
| P11 | PATCH `skillIds: []` clears skills, then restore | `200` | Skills became `[]`, then restored to `[Java, Spring Boot]` | **PASS** |
| P12 | PATCH unknown project | `404` | `404` | **PASS** |
| P13 | Search projects by skill, case-insensitive | `200` matches | `?skill=Java` returned project 1 | **PASS** |
| P14 | Search projects by shared skill | `200` matches | `?skill=Spring%20Boot` returned both projects | **PASS** |
| P15 | Search projects unknown skill | `200 []` | Empty array | **PASS** |
| P16 | Projects by developer ID (owner) | `200` owned projects | Developer 1 → project 1 | **PASS** |
| P17 | Projects by developer ID (member) | `200` owned + joined projects | Inserted a `ProjectMember` row (developer 2, project 1, `CONTRIBUTOR`); developer 2 then returned projects 1 and 2 | **PASS** |
| P18 | Projects by unknown developer ID | `404` | `404` `"Developer with id 999 was not found"` | **PASS** |
| P19 | Create project with unknown owner | `404` | `404` | **PASS** |
| P20 | Invalid `status` enum | `400` | `400` malformed/invalid field value | **PASS** |
| P21 | Unknown skill ID on create | `400` | `400` `"Unknown skill id(s): [999]"` | **PASS** |
| P22 | Validation: missing required fields | `400` + `fieldErrors` | `400` with title/description/status/ownerId errors | **PASS** |

---

## 5. Supporting skill module

| # | Test | Expected | Actual | Result |
|---|---|---|---|---|
| S1 | List skills (empty database) | `200 []` | `200 []` | **PASS** |
| S2 | Create five skills | `201` each | IDs 1–5 created | **PASS** |
| S3 | Duplicate skill name (case-insensitive) | `409` | `409` for `java` after `Java` | **PASS** |
| S4 | List skills after creation | `200`, sorted by name | 5 skills returned | **PASS** |

---

## 6. Common/error handling

| # | Test | Expected | Actual | Result |
|---|---|---|---|---|
| C1 | Malformed JSON | `400` | `400` malformed JSON message | **PASS** |
| C2 | Unknown path | `404` | `404` `"No endpoint exists at this path."` | **PASS** |
| C3 | Unsupported `DELETE` on developer resource | `405` | `405` method-not-allowed message | **PASS** |
| C4 | `GET /health` | `200` text | `200` `"Devconnect backend is LIVE and HEALTHY!!!"` | **PASS** |
| C5 | `GET /api/v1/status` | `200` JSON | `200` service metadata | **PASS** |

---

## 7. Database persistence after restart

Procedure:

1. Created 2 developers, 2 projects, 5 skills and 1 project membership.
2. Queried PostgreSQL directly:
   ```
   developers | projects | skills | members
   -----------+----------+--------+---------
             2 |        2 |      5 |       1
   ```
3. Stopped the application (`kill`).
4. Started the same packaged jar again.
5. Re-queried the API.

| Check | Result |
|---|---|
| Developers still returned after restart | **PASS** |
| Project titles, statuses, skills and owners intact | **PASS** |
| Project membership still returned for developer 2 | **PASS** |
| `createdAt` values unchanged after restart | **PASS** |
| No data re-created or duplicated on startup | **PASS** |

---

## 8. Security/configuration checks

| Check | Result |
|---|---|
| Database password not present in `application.properties` | **PASS** — password comes from `DB_PASSWORD`, default is empty |
| `.env`, local profile and logs ignored by Git | **PASS** — `.gitignore` covers `.env*`, `application-local.properties`, `*.log` |
| Credentials only supplied through environment variables | **PASS** |
| Instructor repository not modified/pushed | **PASS** — only local clone; new repository used |

---

## 9. curl smoke-test script

`scripts/smoke-test.sh` was executed against the running application and database:

```
Total: 28 passed, 0 failed
```

It covers health, skill create/list/duplicate, developer create/list/get/PUT/PATCH/(400/404),
developer skill search, project create/list/get/PUT/PATCH/(400/404), project skill search,
projects by developer (and unknown developer), malformed JSON, unknown path and `405`.

---

## 10. Postman collection

The collection in `postman/` contains request scripts for the same cases.

Command used:

```bash
npx newman run postman/DevConnect-API.postman_collection.json \
  -e postman/DevConnect-Local.postman_environment.json
```

| Check | Result |
|---|---|
| Collection JSON is syntactically valid | **PASS** |
| Collection requests match documented endpoints | **PASS** |
| Collection executed end-to-end with Newman (Postman runtime) | **PASS** — 38 requests, 93 assertions, 0 failures |
| Environment file loaded | **PASS** |

Newman summary:

```
requests            38        failed 0
test-scripts        38        failed 0
prerequest-scripts  39        failed 0
assertions          93        failed 0
```

> The Newman run creates additional uniquely-named test developers/projects, so running it
> repeatedly grows the database. Reset the tables or use a fresh database if you want a
> clean dataset.

---

## 11. Not tested / out of scope

| Item | Status | Reason |
|---|---|---|
| Running the project on Windows/Antigravity | **NOT TESTED** | Verification host was macOS; Windows and Antigravity setup steps are documented in the README |
| Load/concurrency testing | **NOT TESTED** | Not part of LAB 01 |
| Delete endpoints | **NOT IMPLEMENTED** | Not required by the assignment |
| Project membership create/update endpoints | **NOT IMPLEMENTED** | Not required; membership relationship is read in responses |
| Owning-project mutation via PUT/PATCH | **NOT SUPPORTED** | Ownership transfer is outside scope; documented |
| Authentication/authorization | **NOT IMPLEMENTED** | Not part of LAB 01 |

---

## Final status

| Area | Status |
|---|---|
| Maven build | **PASS** |
| Developer endpoints | **PASS** |
| Project endpoints | **PASS** |
| Skill support endpoints | **PASS** |
| Validation, duplicates, unknown IDs | **PASS** |
| PostgreSQL persistence after restart | **PASS** |
| Documentation | **PASS** |
| Postman collection execution (Newman) | **PASS** |
| Windows/Antigravity execution | **NOT TESTED** |

