# DevConnect, Lab 01

Spring Boot REST API for Developers and Projects, with DTOs at the API boundary, service-layer mapping and JPA/PostgreSQL persistence.

Author: Zaira.

## Setup

1. Install Java 17 and PostgreSQL.
2. Create the database and user:
   ```sql
   CREATE USER devconnect_b WITH PASSWORD 'choose-a-password';
   CREATE DATABASE "devconnectB" OWNER devconnect_b;
   ```
3. Set the password as an environment variable (nothing secret is committed):
   - macOS/Linux: `export DB_PASSWORD=choose-a-password`
   - Windows PowerShell: `$env:DB_PASSWORD="choose-a-password"`
   - Optional overrides: `DB_URL`, `DB_USERNAME`
4. Run: `./mvnw spring-boot:run` (server on http://localhost:8080). Tables are created by Hibernate (`ddl-auto=update`).

## Endpoints

| Method | Route | Purpose | Success | Errors |
|---|---|---|---|---|
| POST | `/api/v1/developers` | Create developer | 201 | 400, 409 |
| GET | `/api/v1/developers` | List all | 200 (204 if empty) | |
| GET | `/api/v1/developers/{id}` | Get by id | 200 | 404 |
| PUT | `/api/v1/developers/{id}` | Full update | 200 | 400, 404, 409 |
| PATCH | `/api/v1/developers/{id}` | Partial update | 200 | 400, 404, 409 |
| GET | `/api/v1/developers/search?skill=` | Search by skill | 200 (204 if no match) | 400 |
| POST | `/api/v1/projects` | Create project | 201 | 400, 404, 409 |
| GET | `/api/v1/projects` | List all | 200 (204 if empty) | |
| GET | `/api/v1/projects/{id}` | Get by id | 200 | 404 |
| PUT | `/api/v1/projects/{id}` | Full update | 200 | 400, 404, 409 |
| PATCH | `/api/v1/projects/{id}` | Partial update | 200 | 400, 404, 409 |
| GET | `/api/v1/projects/search?skill=` | Projects whose owner has the skill | 200 (204 if no match) | 400 |
| GET | `/api/v1/projects/developer/{developerId}` | Projects owned by a developer | 200 (204 if none) | 404 |

## DTO fields

**Developer request** (create / PUT / PATCH): `name`, `email`, `phoneNumber`, `bio`, `city`, `skills` (list of skill names), `linkedInUrl`, `githubUrl`, `yearsOfExperience`.
- Create and PUT require `name`, `email`, `phoneNumber`, `bio`. PUT replaces every field (omitted optional fields are cleared).
- PATCH: every field optional. An omitted field and an explicit `null` are both treated as "leave unchanged". If `skills` is sent (even `[]`) the list is replaced.
- Unknown skill names are created with category `General`; existing skills are matched case-insensitively.

**Developer response**: `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `skills` (names), `linkedInUrl`, `githubUrl`, `yearsOfExperience`, `createdAt`, `updatedAt`.

**Project request** (create / PUT / PATCH): `title`, `description`, `status` (`OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`), `ownerId`.
- Create requires `title`, `description`, `ownerId` (`status` defaults to `OPEN`). PUT requires all four. PATCH: all optional, null or omitted means unchanged.

**Project response**: `id`, `title`, `description`, `status`, `ownerId`, `ownerName`, `createdAt`, `updatedAt`.

IDs and timestamps are always server-controlled.

## Rules

- Developer: `email`, `phoneNumber`, `linkedInUrl` and `githubUrl` must be unique (409 otherwise). A developer never conflicts with itself on update.
- Project: one owner cannot have two projects with the same title, case-insensitive (409).
- Unknown id, or unknown `ownerId`: 404.
- Skill search for projects uses the `Project.owner` relationship: projects whose owner has the skill. Results use `DISTINCT`, so no duplicates.

## Project structure

`controller` (HTTP only) -> `service` / `service.Impl` (logic, mapping) -> `repository` (JPA). `dto.developer` and `dto.project` hold the request/response records (`Create...RequestDTO`, `Update...RequestDTO`, `Patch...RequestDTO`, `...ResponseDTO`), `mapper` holds entity-to-DTO conversion, `exception` holds 400/404/409 exceptions.

## Testing

Import `postman/DevConnect-Lab01.postman_collection.json` into Postman (variable `baseUrl` = `http://localhost:8080`) and run the requests in order. Expected status is in each request name where it is not 2xx.

Checks to tick after running:

- [ ] Create and retrieve a developer and a project
- [ ] List developers and projects
- [ ] PUT then PATCH, untouched fields stay unchanged
- [ ] Skill search with a matching and a non-matching skill (developers and projects)
- [ ] Projects by developer id
- [ ] Unknown id returns 404, duplicate returns 409
- [ ] Data is still there after restarting the app
- [ ] Response JSON has no nested entities or unintended fields

## Incomplete work / notes

- Bean Validation, global exception handling, authentication and pagination are out of scope for this lab and not implemented.
- `ProjectMember` has no endpoints (not required by the lab).
