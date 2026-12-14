# DevConnect – Lab 01 (Group C)

Spring Boot REST API with two modules: **Developer** and **Project**.
Layers: Controller → Service (+ Mapper) → Repository → PostgreSQL. DTOs are used at the API boundary; entities are never returned.

## Setup
1. Install JDK 17+, PostgreSQL, Postman.
2. Create the database and user:
   ```sql
   CREATE DATABASE devconnectc;
   CREATE USER devconnect_c WITH PASSWORD 'choose-your-own';
   GRANT ALL PRIVILEGES ON DATABASE devconnectc TO devconnect_c;
   -- PostgreSQL 15+ also needs:  \c devconnectc  then  GRANT ALL ON SCHEMA public TO devconnect_c;
   ```
3. Set the password as an environment variable (it is NOT stored in git):
   - Mac/Linux: `export DB_PASSWORD=choose-your-own`
   - Windows PowerShell: `$env:DB_PASSWORD="choose-your-own"`
   - IntelliJ: Run → Edit Configurations → Environment variables → `DB_PASSWORD=choose-your-own`
   - Optional overrides: `DB_URL`, `DB_USERNAME`.
4. Run: `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`). Server: `http://localhost:8080`.

## Endpoints
Base path: `/api/v1`

| Method | URL | Purpose | Success | Errors |
|---|---|---|---|---|
| POST | `/developers` | Create developer | 201 | 409 duplicate email/phone, 400 invalid body |
| GET | `/developers` | List all | 200 | – |
| GET | `/developers/{id}` | Get one | 200 | 404 |
| PUT | `/developers/{id}` | Full update | 200 | 404, 409, 400 |
| PATCH | `/developers/{id}` | Partial update | 200 | 404, 409, 400 |
| GET | `/developers/search?skill=java` | Search by skill (case-insensitive) | 200 (empty list if none) | 400 blank skill |
| POST | `/projects` | Create project | 201 | 404 owner missing, 409 duplicate title for same owner, 400 |
| GET | `/projects` | List all | 200 | – |
| GET | `/projects/{projectId}` | Get one | 200 | 404 |
| PUT | `/projects/{projectId}` | Full update | 200 | 404, 409, 400 |
| PATCH | `/projects/{projectId}` | Partial update | 200 | 404, 409, 400 |
| GET | `/projects/search?skill=java` | Search by skill / tech stack | 200 (empty list if none) | 400 blank skill |
| GET | `/projects/developer/{developerId}` | Projects a developer owns or is a member of | 200 (empty list if none) | 404 unknown developer |

## Request / response fields

**Developer request (POST and PUT)** – `name`*, `email`*, `phoneNumber`*, `bio`*, `yearsOfExperience`* (0–60), `city`, `githubUrl`, `linkedInUrl`, `skills` (list of skill names). (* required)
**Developer PATCH** – same fields, all optional.
**Developer response** – `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `skills` (names), `ownedProjectIds`, `createdAt`, `updatedAt`.

**Project request (POST and PUT)** – `projectTitle`*, `projectDescription`*, `ownerId`* (existing developer), `skills` (tags), `techStack` (skill names), `gitHubUrl`.
**Project PATCH** – same fields, all optional.
**Project response** – `projectId`, `projectTitle`, `projectDescription`, `skills`, `techStack`, `ownerId`, `ownerName`, `memberIds`, `gitHubUrl`, `projectCreatedAt`.

`id`, `projectId`, `createdAt` and `projectCreatedAt` are server-controlled and ignored if sent.

## PUT vs PATCH rules
- **PUT** replaces everything. Required fields must be sent; optional fields left out become empty (null / empty list).
- **PATCH** changes only the fields that are sent. **A field that is missing OR explicitly `null` is left unchanged** (so PATCH cannot clear a field; use PUT for that). For list fields (`skills`, `techStack`): omitted/null = unchanged, `[]` = clear the list, `["x"]` = replace the list.

## Other rules
- Developer `email` and `phoneNumber` must be unique → 409 otherwise (also checked on PUT/PATCH against *other* developers).
- A developer cannot own two projects with the same title (case-insensitive) → 409.
- Unknown skill names are created automatically in the `skills` table.
- Search results never contain duplicates (`DISTINCT` in the JPQL).

## Changes made to the starter
- Removed `Project.memberIds` (its table name clashed with the `ProjectMember` entity table); member IDs now come from the `members` relationship.
- Fixed `Developer.setSkills/addSkills` (null check was backwards), added getters/setters to `Skill`, fixed the skill JPQL (`s.name`).
- Moved the DB password out of `application.properties` into the `DB_PASSWORD` environment variable.

## Checks performed (Postman collection: `postman/DevConnect.postman_collection.json`)
Tick these after running the collection top to bottom:
- [ ] Developer: create, get by id, list, PUT, PATCH (untouched fields unchanged), search match + no match, unknown id (404), duplicate (409)
- [ ] Project: create, get by id, list, PUT, PATCH (untouched fields unchanged), search match + no match, projects by developer, unknown id (404), duplicate (409), unknown developer (404)
- [ ] Data still present after stopping and restarting the app
- [ ] JSON has no recursive/nested entities and no extra fields

## Incomplete work
None known.
