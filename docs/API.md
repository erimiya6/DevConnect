# DevConnect API — Endpoint Reference

Base URL: `http://localhost:8080`
Content type for request bodies: `application/json`

All examples assume the application is running and PostgreSQL is configured as described
in the README. IDs in examples are illustrative; use IDs returned by your own requests.

---

## Conventions

- **IDs and timestamps are server-controlled.** Sending `developerId`, `projectId`,
  `createdAt` or `updatedAt` in a request body has no effect.
- **Skill IDs must exist.** Send `"skillIds": [1, 2]`; unknown IDs return `400`.
- **Lists return `200` with `[]`** when nothing matches.
- **Errors** use one JSON shape with `timestamp`, `status`, `error`, `message`, `path`
  and optional `fieldErrors`.
- **PATCH** only changes fields present in the body. See the null-handling table in the
  README or at the end of this document.

---

## Health

### `GET /health`

```http
HTTP/1.1 200 OK
Content-Type: text/plain;charset=UTF-8

Devconnect backend is LIVE and HEALTHY!!!
```

### `GET /api/v1/status`

```json
{
  "Service": "DevConnect",
  "Status": "Running",
  "Version": "1.0.0",
  "Timestamp": "2026-12-13T00:19:00"
}
```

---

## Skills (supporting resource)

### `GET /api/v1/skills`

`200 OK`

```json
[
  { "skillId": 1, "name": "Java", "category": "Programming Language" },
  { "skillId": 2, "name": "Spring Boot", "category": "Framework" },
  { "skillId": 3, "name": "PostgreSQL", "category": "Database" }
]
```

### `POST /api/v1/skills`

Request:

```json
{
  "name": "Docker",
  "category": "DevOps"
}
```

`201 Created` + `Location: http://localhost:8080/api/v1/skills/5`

```json
{
  "skillId": 5,
  "name": "Docker",
  "category": "DevOps"
}
```

Errors:

| Status | Reason |
|---|---|
| `400` | `name` or `category` missing/blank |
| `409` | Skill name already exists (case-insensitive) |

---

## Developers

### `POST /api/v1/developers`

Request:

```json
{
  "name": "Aarav Sharma",
  "email": "aarav@example.com",
  "phoneNumber": "+91 98765 43210",
  "bio": "Backend developer learning Spring Boot.",
  "yearsOfExperience": 3.5,
  "city": "Bengaluru",
  "githubUrl": "aarav-dev",
  "linkedInUrl": "https://linkedin.com/in/aarav-sharma",
  "skillIds": [1, 2]
}
```

`201 Created` + `Location: http://localhost:8080/api/v1/developers/1`

```json
{
  "developerId": 1,
  "name": "Aarav Sharma",
  "email": "aarav@example.com",
  "phoneNumber": "+91 98765 43210",
  "bio": "Backend developer learning Spring Boot.",
  "city": "Bengaluru",
  "yearsOfExperience": 3.5,
  "githubUrl": "aarav-dev",
  "linkedInUrl": "https://linkedin.com/in/aarav-sharma",
  "skills": [
    { "skillId": 1, "name": "Java", "category": "Programming Language" },
    { "skillId": 2, "name": "Spring Boot", "category": "Framework" }
  ],
  "createdAt": "2026-12-13T00:19:03.367310",
  "updatedAt": "2026-12-13T00:19:03.367363"
}
```

Validation rules:

| Field | Rule |
|---|---|
| `name` | required, 2–100 characters |
| `email` | required, valid email, max 150, unique (case-insensitive) |
| `phoneNumber` | required, 7–20 digits, optional leading `+`, may contain spaces/`()`/`-`, unique |
| `bio` | required, max 2000 characters |
| `yearsOfExperience` | required, 0–60 |
| `city` | optional, max 100 |
| `githubUrl` | optional, max 255, unique (case-insensitive) |
| `linkedInUrl` | optional, max 255, unique (case-insensitive) |
| `skillIds` | optional list of positive existing skill IDs |

Errors: `400` validation/unknown skill, `409` duplicate email/phone/GitHub/LinkedIn.

### `GET /api/v1/developers`

`200 OK` with an array of developer response objects (same shape as above).

### `GET /api/v1/developers/{id}`

`200 OK` with one developer response object.

`404 Not Found` when the ID does not exist:

```json
{
  "timestamp": "2026-12-13T00:19:07.951070",
  "status": 404,
  "error": "Not Found",
  "message": "Developer with id 999 was not found",
  "path": "/api/v1/developers/999"
}
```

### `PUT /api/v1/developers/{id}`

Full replacement. All required fields must be present. Optional fields that are omitted
are cleared (including `skillIds`).

Request:

```json
{
  "name": "Aarav Sharma",
  "email": "aarav@example.com",
  "phoneNumber": "+91 98765 43210",
  "bio": "Backend developer focused on REST APIs.",
  "yearsOfExperience": 4,
  "city": "Hyderabad",
  "githubUrl": "aarav-dev",
  "linkedInUrl": "https://linkedin.com/in/aarav-sharma",
  "skillIds": [1, 3, 4]
}
```

`200 OK` with the updated developer. `developerId` and `createdAt` stay unchanged;
`updatedAt` changes.

`404` unknown ID, `409` duplicate values, `400` validation/unknown skill.

### `PATCH /api/v1/developers/{id}`

Only the provided fields change.

Request (only the city):

```json
{
  "city": "Mumbai"
}
```

`200 OK` — every other field keeps its previous value.

Clear an optional field explicitly:

```json
{
  "city": null,
  "githubUrl": null
}
```

`200 OK` — `city` and `githubUrl` become `null`.

Invalid required-field clear:

```json
{
  "name": null
}
```

`400 Bad Request`:

```json
{
  "timestamp": "2026-12-13T00:19:17.259420",
  "status": 400,
  "error": "Bad Request",
  "message": "name must not be null or blank in a PATCH request",
  "path": "/api/v1/developers/1"
}
```

Clear all skills:

```json
{
  "skillIds": []
}
```

or

```json
{
  "skillIds": null
}
```

### `GET /api/v1/developers/search?skill=Java`

Case-insensitive **exact** skill-name match. URL-encode spaces, e.g.
`?skill=Spring%20Boot`.

`200 OK`:

```json
[
  {
    "developerId": 1,
    "name": "Aarav Sharma",
    "skills": [
      { "skillId": 1, "name": "Java", "category": "Programming Language" }
    ]
  }
]
```

No match → `200 []`. Missing/blank parameter → `400`.

---

## Projects

### `POST /api/v1/projects`

Request:

```json
{
  "title": "DevConnect API",
  "description": "REST API for developers and their projects.",
  "status": "OPEN",
  "ownerId": 1,
  "skillIds": [1, 2]
}
```

`201 Created` + `Location: http://localhost:8080/api/v1/projects/1`

```json
{
  "projectId": 1,
  "title": "DevConnect API",
  "description": "REST API for developers and their projects.",
  "status": "OPEN",
  "owner": {
    "developerId": 1,
    "name": "Aarav Sharma"
  },
  "members": [],
  "skills": [
    { "skillId": 1, "name": "Java", "category": "Programming Language" },
    { "skillId": 2, "name": "Spring Boot", "category": "Framework" }
  ],
  "createdAt": "2026-12-13T00:19:24.038168",
  "updatedAt": "2026-12-13T00:19:24.038168"
}
```

Validation rules:

| Field | Rule |
|---|---|
| `title` | required, 3–150 characters |
| `description` | required, max 4000 characters |
| `status` | required, one of `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED` |
| `ownerId` | required, positive, must reference an existing developer |
| `skillIds` | optional list of positive existing skill IDs |

Errors: `400` validation/invalid status/unknown skill, `404` unknown owner.

### `GET /api/v1/projects`

`200 OK` with an array of project response objects.

### `GET /api/v1/projects/{id}`

`200 OK` with one project response object.

`404 Not Found` when the project does not exist.

### `PUT /api/v1/projects/{id}`

Full replacement of the mutable project fields. The owner cannot be changed.

Request:

```json
{
  "title": "DevConnect API v2",
  "description": "Completed REST API with DTOs and PostgreSQL.",
  "status": "COMPLETED",
  "skillIds": [1]
}
```

`200 OK` with the updated project. `projectId`, `owner` and `createdAt` stay unchanged;
`updatedAt` changes. Omitted `skillIds` clears the skills list.

`404` unknown ID, `400` validation/unknown skill.

### `PATCH /api/v1/projects/{id}`

Only the provided fields change.

Request:

```json
{
  "status": "IN_PROGRESS"
}
```

`200 OK` — title, description, owner and skills keep their previous values.

Clear required skills:

```json
{
  "skillIds": []
}
```

Invalid required-field clear:

```json
{
  "title": null
}
```

`400 Bad Request`:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "title must not be null or blank in a PATCH request",
  "path": "/api/v1/projects/1"
}
```

### `GET /api/v1/projects/search?skill=Spring%20Boot`

Case-insensitive **exact** match on the project's required skills.

`200 OK` with matching projects. No match → `200 []`.

### `GET /api/v1/projects/developer/{developerId}`

Returns every project where the developer is the **owner** or an **enrolled member**.

`200 OK`:

```json
[
  {
    "projectId": 1,
    "title": "DevConnect API v2",
    "owner": { "developerId": 1, "name": "Aarav Sharma" },
    "members": [
      {
        "projectMemberId": 1,
        "developer": { "developerId": 2, "name": "Meera Iyer" },
        "memberRole": "CONTRIBUTOR",
        "joinedAt": "2026-12-13T00:19:37.205503"
      }
    ],
    "status": "IN_PROGRESS",
    "skills": [
      { "skillId": 1, "name": "Java", "category": "Programming Language" }
    ]
  }
]
```

`404 Not Found` when the developer ID does not exist.

---

## PATCH null-handling summary

| Field type | Omitted | Explicit `null` | Empty list |
|---|---|---|---|
| Required text (`name`, `title`, etc.) | unchanged | `400` | `400` (blank/too short) |
| Required number (`yearsOfExperience`) | unchanged | `400` | n/a |
| Required enum (`status`) | unchanged | `400` | n/a |
| Nullable text (`city`, `githubUrl`, `linkedInUrl`) | unchanged | cleared | n/a |
| `skillIds` | unchanged | cleared | cleared |

---

## HTTP status summary

| Status | Meaning in this API |
|---|---|
| `200` | Successful read/replace/partial update |
| `201` | Resource created; `Location` header points to it |
| `400` | Validation failure, malformed JSON, bad enum, unknown skill, bad path variable |
| `404` | Developer/project/path not found |
| `405` | HTTP method not supported by the endpoint |
| `409` | Duplicate email/phone/GitHub/LinkedIn/skill name |
| `500` | Unexpected server error (details in logs only) |
