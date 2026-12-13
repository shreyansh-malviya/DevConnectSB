# DevConnect API — Group B

Spring Boot Lab 01: "Complete the DevConnect API". This completes the
Developer and Project modules on top of the Group B starter
(`com.devconnect.DevConnect`), retaining the group's existing packages,
entity model and layered structure (Controller → Service → Repository, with
a DTO boundary at the controller).

## Tech stack

- Java 17 (compiled/run with JDK 21), Spring Boot 4.1.2 (Spring MVC, Spring
  Data JPA), Maven
- PostgreSQL 16 (Hibernate `ddl-auto=update`)

## Running it

1. Create a Postgres database/user (any names work, see step 2):
   ```sql
   CREATE USER devconnect_b WITH PASSWORD 'yourpassword';
   CREATE DATABASE devconnectb OWNER devconnect_b;
   ```
2. Provide connection details via environment variables (no credentials are
   committed — `application.properties` only has safe local-dev fallbacks):
   ```bash
   export DB_URL=jdbc:postgresql://localhost:5432/devconnectb
   export DB_USERNAME=devconnect_b
   export DB_PASSWORD=yourpassword
   ```
3. `mvn spring-boot:run` (default port 8080, override with
   `-Dspring-boot.run.arguments=--server.port=XXXX`).

Hibernate creates/updates all tables automatically on startup
(`spring.jpa.hibernate.ddl-auto=update`).

## API

All endpoints are under `/api/v1`.

### Developers (`/api/v1/developers`)

| Method | Path | Notes |
|---|---|---|
| GET | `/` | List all developers. `204` if none. |
| GET | `/{id}` | `404` if not found. |
| GET | `/search?skill=X` | Developers who have skill X (case-insensitive). `204` if none match. |
| GET | `/{id}/projects` | Projects owned by this developer. `404` if the developer doesn't exist, `204` if they own none. |
| POST | `/` | Create. `409` if email or phone number is already registered. |
| PUT | `/{id}` | Full replace — every field is required and is overwritten, including `skills` (sending `skills` replaces the whole list). `404` if not found. |
| PATCH | `/{id}` | Partial update — see null-handling convention below. `404` if not found. |

**Request/response fields** (Developer): `name`, `email`, `phoneNumber`,
`bio`, `city`, `skills` (list of plain skill-name strings, e.g.
`["Java", "React"]` — resolved/created server-side against the `skills`
table, matched case-insensitively), `yearsOfExperience`, `linkedInUrl`,
`githubUrl`, plus server-assigned `developerId`, `createdAt`, `updatedAt`.
`CreateDeveloperRequestDTO` (POST body) does not accept `city`/`skills` —
those are set afterwards via PUT/PATCH, matching the starter's original
design for that DTO.

**PATCH null-handling convention** (documented in
`PatchDeveloperRequestDTO`'s Javadoc): a field that is omitted from the JSON
body, or explicitly sent as JSON `null`, leaves the existing value
unchanged (plain POJO deserialization can't tell those two cases apart, so
they're treated identically — this protects required fields like `email`
from being accidentally wiped by a partial update). The one exception is
`city`: sending `"city": ""` is treated as an explicit "clear it" signal,
since an empty string *is* distinguishable from a missing/null field.

### Projects (`/api/v1/projects`)

| Method | Path | Notes |
|---|---|---|
| GET | `/` | List all projects. `204` if none. |
| GET | `/{id}` | `404` if not found. |
| GET | `/search?skill=X` | Projects whose owner or any member has skill X. `204` if none match. |
| POST | `/` | Create. Body takes `ownerId` (resolved via `DeveloperRepository`, never a nested Developer object). `400` if `ownerId` doesn't exist. |
| PUT | `/{id}` | Full replace, including re-pointing `ownerId`. `404` if project not found, `400` if the new `ownerId` doesn't exist. |
| PATCH | `/{id}` | Partial update, same omitted/null-leaves-unchanged convention as Developer (no clearable field here, since every Project field is mandatory on the entity). `404` / `400` as above. |

**Request/response fields** (Project): `title`, `description`, `status`
(one of `OPEN` / `IN_PROGRESS` / `COMPLETED` / `CANCELLED`, case-insensitive
on input; defaults to `OPEN` on create if omitted), `ownerId` on
create/update requests. The response embeds `owner` as a bounded
`DeveloperSummaryDTO` (`developerId`, `name`, `email` only — never the full
Developer entity or its own nested projects/skills) and `members` as a list
of `{ developer: DeveloperSummaryDTO, role, joinedAt }`.

**Skill-search design note**: `Project` has no direct relationship to
`Skill` in the entity model (per the lab's instruction to retain the
existing model rather than add new fields), so the search traverses the
existing relationships: `Project → owner → skills` and
`Project → members → developer → skills`. A project matches if *either*
its owner or any of its members has the given skill — the owner is a
developer working on the project just as much as a member, so excluding
them from the search would under-match. (Note: there is currently no
endpoint to add `ProjectMember` rows — that wasn't in the required endpoint
list for this lab — so in practice, until members are seeded directly in
the DB, this search effectively matches on the owner's skills.)

## Bugs found and fixed in the starter

- `DeveloperServiceImpl.addDeveloper` referenced a local variable before its
  declaration (compile error), and only ever mapped the `name` field from
  the request DTO.
- `DeveloperRepository.findDevelopersBySkill`'s JPQL compared a `Skill`
  entity to a string (`LOWER(s)`) instead of `LOWER(s.name)` — would never
  have matched anything if it had compiled against real usage.
- `DeveloperRepository.existsByEmailOrPhoneNumber` was a native query with
  invalid SQL (`COUNT` with no argument) mapped to a `boolean` return type,
  which Spring Data JPA doesn't support from a native query. Removed —
  redundant with the already-correct `findByEmailOrPhoneNumber(...).isPresent()`.
- `CreateDeveloperRequestDTO`'s phone number `@Pattern` had `regexp = ""`,
  which only matches an empty string, so no real phone number could ever
  pass validation. Replaced with a sensible phone pattern.
- `Developer.setSkills` appended (`addAll`) instead of replacing the list,
  so a PUT (full replace semantics) would have silently accumulated
  duplicate skills on every call instead of actually replacing them.
- `Project` was missing getters/setters for everything except `owner` and
  `members` (`projectId`, `title`, `description`, `status`, `createdAt`,
  `updatedAt`).
- `DeveloperController`'s PATCH endpoint had a `@PathVariable` name
  (`developerId`) that didn't match the route (`/{id}`), and was missing
  `@RequestBody` on its parameter, so it would never have resolved either
  value correctly.
- `DeveloperResponseDTO` was an empty stub class.
- The hardcoded Postgres password in `application.properties` was removed
  in favor of environment variables (see "Running it" above), per the
  lab's "do not commit passwords" instruction.

## Out of scope (per the assignment brief)

Bean Validation enforcement beyond what the starter already had wired up,
global exception handling, authentication, and pagination were explicitly
out of scope for this lab and are not implemented.

## Verification performed

All of the following were exercised manually via `curl` against a local
run (see commit history / this session's work for the exact commands):

- Create + get-by-id for Developer and Project
- List (including the empty/`204` case)
- Full update (PUT) and partial update (PATCH) for both — PATCH was
  specifically checked to confirm fields left out of the request body
  really do stay unchanged in the response
- Skill-based search for both Developer and Project, including a
  non-matching skill (`204`)
- `GET /developers/{id}/projects`
- Unknown-id handling (`404`) for get/update on both resources, and for the
  projects-by-developer-id endpoint
- Duplicate email/phone on Developer create (`409`) and an invalid
  `ownerId` on Project create (`400`)
- Restarted the application and confirmed all previously created data was
  still present (`ddl-auto=update` does not drop data)
