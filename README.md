# DevConnect API (Group C)

Spring Boot REST API for managing **Developers** and **Projects** with PostgreSQL and Spring Data JPA, using request/response DTOs at all controller boundaries.

## Group Info
- **Group:** Group C
- **Starter Repository:** `github.com/ayushsharmasst/DevConnectGroupC`
- **Stack:** Java 17, Spring Boot 4.1.2, Spring Web MVC, Spring Data JPA, PostgreSQL

---

## Setup & Database Configuration

1. Make sure PostgreSQL is running locally on port `5432` and create the database and user:
   ```sql
   CREATE USER devconnect_c WITH PASSWORD 'your_local_password';
   CREATE DATABASE devconnectc OWNER devconnect_c;
   ```
2. Provide database credentials using environment variables (credentials are not hardcoded in `application.properties`):
   ```bash
   export DB_URL=jdbc:postgresql://localhost:5432/devconnectc
   export DB_USERNAME=devconnect_c
   export DB_PASSWORD=your_local_password
   ```
   Alternatively, create an ignored `src/main/resources/application-local.properties` file and run with `--spring.profiles.active=local`.
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   The server starts on `http://localhost:8080`. Hibernate (`ddl-auto=update`) creates/updates the schema (`developers`, `skills`, `developer_skills`, `projects`, `project_skills`, `project_tech_stack`, `project_members`).

---

## Endpoints

### Health
- `GET /health` - Plain text health check
- `GET /api/v1/status` - JSON service status

### Developers (`/api/v1/developers`)
- `POST /api/v1/developers` - Create a developer (`201 Created`, `400 Bad Request` on missing required fields, `409 Conflict` on duplicate email/phone)
- `GET /api/v1/developers` - List all developers (`200 OK`, returns `List<DeveloperSummaryResponse>`)
- `GET /api/v1/developers/{id}` - Get developer by ID (`200 OK`, `404 Not Found` if missing)
- `GET /api/v1/developers/search?skill={skill}` - Case-insensitive skill search (`200 OK`, `400 Bad Request` if `skill` is blank)
- `PUT /api/v1/developers/{id}` - Full update (`200 OK`, `404 Not Found`, `409 Conflict` on duplicate email/phone)
- `PATCH /api/v1/developers/{id}` - Partial update (`200 OK`, `404 Not Found`, `400 Bad Request`, `409 Conflict`)

### Projects (`/api/v1/projects`)
- `POST /api/v1/projects` - Create a project (`201 Created`, `400 Bad Request`, `404 Not Found` if owner/member ID missing, `409 Conflict` on duplicate title for same owner or duplicate member)
- `GET /api/v1/projects` - List all projects (`200 OK`, returns `List<ProjectSummaryResponse>`)
- `GET /api/v1/projects/{projectId}` - Get project by ID (`200 OK`, `404 Not Found` if missing)
- `GET /api/v1/projects/search?skill={skill}` - Case-insensitive skill/tech-stack search (`200 OK`, `400 Bad Request` if `skill` is blank)
- `GET /api/v1/projects/developer/{developerId}` - List projects owned by or joined by a developer (`200 OK`, `404 Not Found` if developer does not exist)
- `PUT /api/v1/projects/{projectId}` - Full update (`200 OK`, `404 Not Found`, `400 Bad Request`, `409 Conflict`)
- `PATCH /api/v1/projects/{projectId}` - Partial update (`200 OK`, `404 Not Found`, `400 Bad Request`, `409 Conflict`)

---

## Request & Response DTO Contracts

### Developer DTOs
- **CreateDeveloperRequest / ReplaceDeveloperRequest**
  - Required: `name`, `phoneNumber`, `email`, `bio`
  - Optional: `city`, `skills` (`List<String>`), `yearsOfExperience` (`Double`, >= 0), `githubUrl`, `linkedInUrl`
  - On `PUT`, omitting optional fields clears them (`null` or empty list) to reflect full replacement.
- **PatchDeveloperRequest**
  - All fields optional.
  - Omitted fields remain unchanged.
  - Explicit `null` on nullable fields (`city`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`) clears the value; explicit `null` or `[]` on `skills` clears skills. Explicit `null` on required fields (`name`, `phoneNumber`, `email`, `bio`) returns `400 Bad Request`.
- **DeveloperResponse** (single-object / create / update)
  - `id`, `name`, `phoneNumber`, `email`, `bio`, `city`, `skills` (`id`, `name`, `category`), `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `ownedProjectIds`, `joinedProjectIds`, `createdAt`, `updatedAt`
- **DeveloperSummaryResponse** (list / search)
  - `id`, `name`, `email`, `bio`, `city`, `skills`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`

### Project DTOs
- **CreateProjectRequest / ReplaceProjectRequest**
  - Required: `projectTitle`, `projectDescription`, `ownerId`
  - Optional: `skills` (`List<String>`), `techStack` (`List<String>`), `gitHubUrl`, `members` (`List<{ developerId, role }>` where `role` is `ADMIN`, `MENTOR`, or `MEMBER`, defaulting to `MEMBER`)
  - On `PUT`, omitting optional fields clears them (`null` or empty list).
- **PatchProjectRequest**
  - All fields optional.
  - Omitted fields remain unchanged.
  - Explicit `null` clears `gitHubUrl`, or clears `skills` / `techStack` / `members` to empty lists. Explicit `null` on required fields (`projectTitle`, `projectDescription`, `ownerId`) returns `400 Bad Request`.
- **ProjectResponse** (single-object / create / update)
  - `projectId`, `projectTitle`, `projectDescription`, `skills`, `techStack`, `owner` (`id`, `name`, `email`), `members` (`developerId`, `developerName`, `role`, `joinedAt`), `gitHubUrl`, `projectCreatedAt`
- **ProjectSummaryResponse** (list / search / by-developer)
  - `projectId`, `projectTitle`, `projectDescription`, `skills`, `techStack`, `ownerId`, `ownerName`, `memberCount`, `gitHubUrl`, `projectCreatedAt`

IDs (`id`, `projectId`) and timestamps (`createdAt`, `updatedAt`, `projectCreatedAt`, `joinedAt`) are always managed server-side.

---

## Postman Collection & Verification

- Import [`postman/DevConnect_GroupC.postman_collection.json`](postman/DevConnect_GroupC.postman_collection.json) into Postman to test all Developer and Project endpoints, including matching/non-matching skill searches, unknown IDs (`404`), duplicate checks (`409`), and `PUT` vs `PATCH` behavior.
- Automated checks run in this repo:
  - `DeveloperControllerTest` and `ProjectControllerTest` (`@WebMvcTest` with `MockMvc`) verifying HTTP status codes, JSON DTO payloads, and `PATCH` omitted vs explicit `null` deserialization.
  - `DeveloperServiceImplTest` and `ProjectServiceImplTest` verifying create, get, list, skill search, projects-by-developer lookup, `PUT` replacement, `PATCH` partial updates, and conflict/not-found handling.
- **Note on local DB verification:** `DevConnectApplicationTests` (`@SpringBootTest`) and end-to-end Postman calls against PostgreSQL require `DB_PASSWORD` (and matching local Postgres role/database) to be configured in your environment before running.
