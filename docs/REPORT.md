# LAB 01 — Submission Report

**Student:** Kannuru Erimiya (GitHub `erimiya6`)
**Assigned group:** GROUP B
**Starter repository:** https://github.com/ayushsharmasst/DevConnectGroupB (cloned, not pushed to)
**Submission repository:** https://github.com/erimiya6/DevConnect (public)
**Report date:** 2026-12-13

## Scope delivered

The instructor's Group B starter was completed in place. Its package structure, entities
(`Developer`, `Skill`, `Project`, `ProjectMember`, enums) and relationships were retained.
Developer and Project modules were implemented end to end, with DTOs, validation, error
handling and PostgreSQL persistence.

| Requirement | Status |
|---|---|
| Developer: create, list, get by ID, PUT, PATCH | **PASS** |
| Developer: search by skills | **PASS** |
| Project: create, list, get by ID, PUT, PATCH | **PASS** |
| Project: search by skills | **PASS** |
| Project: get projects by developer ID (owner or member) | **PASS** |
| Request/response DTOs; no JPA entities exposed | **PASS** |
| IDs/timestamps server-controlled | **PASS** |
| PATCH preserves omitted fields; explicit-null behaviour documented | **PASS** |
| Relationships represented by IDs or bounded summaries | **PASS** |
| Controllers, service interfaces, implementations, repositories, derived/JPQL queries | **PASS** |
| PostgreSQL only; credentials not committed | **PASS** |
| README, API docs, DB setup, testing checklist | **PASS** |
| Postman collection (+ environment) | **PASS** |
| New public repository; instructor repo untouched; no force-push | **PASS** |

## Verified results

| Check | Result | Evidence |
|---|---|---|
| `mvnw clean package` | **PASS** | `Tests run: 1, Failures: 0, Errors: 0` — BUILD SUCCESS |
| Application starts and connects to PostgreSQL | **PASS** | `/health` returns 200 |
| All Developer endpoints, including duplicates/unknown IDs/PATCH nulls | **PASS** | curl run, `docs/TESTING.md` §3 |
| All Project endpoints, including search/by-developer/unknown IDs | **PASS** | curl run, `docs/TESTING.md` §4 |
| Projects by developer includes a membership row | **PASS** | `project_members` row inserted, returned by API |
| Persistence after application restart | **PASS** | records and relations returned unchanged, `docs/TESTING.md` §7 |
| curl smoke script (`scripts/smoke-test.sh`) | **PASS** | 28 passed, 0 failed |
| Postman collection via Newman | **PASS** | 38 requests, 93 assertions, 0 failures |
| Repository is public, default branch `main`, remote SHA = local HEAD | **PASS** | `git ls-remote` / GitHub API |
| No application credentials committed | **PASS** | secret scan; only `DB_PASSWORD` placeholder |
| Instructor repository not pushed to | **PASS** | fresh git history; origin is `erimiya6/DevConnect` |

## Not tested / out of scope

| Item | Status | Reason |
|---|---|---|
| Running on Windows with Antigravity (student's IDE/OS) | **NOT TESTED** | Verification performed on macOS; Windows and Antigravity instructions are documented in the README |
| Manual Postman GUI run | **NOT TESTED** | The same collection was executed with Newman (Postman's CLI runtime) |
| Load/concurrency testing | **NOT TESTED** | Not part of LAB 01 |
| Delete endpoints | **NOT IMPLEMENTED** | Not required |
| Project-member write endpoints | **NOT IMPLEMENTED** | Not required; membership is read in responses and used by the by-developer query |
| Ownership transfer via PUT/PATCH | **NOT SUPPORTED** | Outside the required scope; documented |
| Authentication/authorization | **NOT IMPLEMENTED** | Not part of LAB 01 |

## Notes and deviations

- `Project.skills` (`project_skills` join table) was added because the starter had no
  project→skill relationship and the assignment requires project skill search. Existing
  relationships were not modified.
- A small Skill read/create resource (`/api/v1/skills`) was added so the skill IDs required
  by developer/project requests can be created through the API.
- Empty lists return `200 []` rather than the starter's `204`.
- The repository uses a fresh git history so the starter's committed database password is
  not republished.
