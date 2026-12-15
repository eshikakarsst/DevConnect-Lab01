# DevConnect – Developer & Project Management API

A Spring Boot REST API for managing developer profiles and projects, built with a layered architecture (Controller, Service, Repository, Entity, DTO) and backed by PostgreSQL.

## Tech Stack

- Java 17 or later
- Spring Boot 4 (Web MVC, Validation, Spring Data JPA / Hibernate)
- PostgreSQL (runtime) & H2 (in-memory tests)
- Maven (`./mvnw`) & JUnit 5

## Project Structure

```text
src/main/java/com/devconnect/DevConnect/
├── controller/
│   ├── DeveloperController.java
│   ├── HealthController.java
│   └── ProjectController.java
├── dto/
│   ├── developer/
│   └── project/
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
├── service/
│   ├── DeveloperService.java
│   ├── ProjectService.java
│   └── Impl/
└── DevConnectApplication.java
```

## Database Configuration & Run

Create the PostgreSQL database first, then export the connection settings in your environment (credentials are not stored in source control):

```sh
export DB_URL='jdbc:postgresql://localhost:5432/devconnectB'
export DB_USERNAME='your_database_user'
export DB_PASSWORD='your_database_password'
./mvnw spring-boot:run
```

The application listens on `http://localhost:8080`. The development schema is managed with Hibernate `ddl-auto=update`; use database migrations for production.

## API Reference

Developer and project endpoints are prefixed with `/api/v1`.

### Health & Status

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/health` | Plain-text health check |
| `GET` | `/api/v1/status` | Service status JSON (`Service`, `Status`, `Version`, `Timestamp`) |

### Developers

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/developers` | Create a developer (`201 Created`) |
| `GET` | `/api/v1/developers` | List all developers |
| `GET` | `/api/v1/developers/{id}` | Get a developer by ID |
| `PUT` | `/api/v1/developers/{id}` | Fully replace a developer profile |
| `PATCH` | `/api/v1/developers/{id}` | Partially update a developer profile |
| `GET` | `/api/v1/developers/search?skill=Java` | Search developers by skill (case-insensitive) |

**Request fields:**
- Required on `POST` and `PUT`: `name` (2–100 chars), `email`, `phoneNumber` (10 digits), `bio` (max 2000 chars), `yearsOfExperience` (`0`–`60`)
- Optional on `POST` and `PUT`: `gitHubUrl` (GitHub username, 1–39 chars), `linkedInUrl` (max 255 chars)
- Supported on `PATCH` only: `city`

**Behavior notes:**
- `PUT` clears omitted `gitHubUrl` / `linkedInUrl` to `null` and does not modify `city` or `skills`.
- `PATCH` leaves omitted fields unchanged; explicit `null` or blank values are rejected (`400 Bad Request`) for `name`, `email`, `phoneNumber`, and `bio`, while explicit `null` clears optional `yearsOfExperience`, `gitHubUrl`, `linkedInUrl`, and `city`.
- Duplicate `email`, `phoneNumber`, `gitHubUrl`, or `linkedInUrl` values return `409 Conflict` across `POST`, `PUT`, and `PATCH`.
- Request payloads use `gitHubUrl` and `linkedInUrl`, while response payloads return `githubUrl` and `linkedinUrl` (and omit `phoneNumber` and `city`).

### Projects

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/projects` | Create a project (`201 Created`) |
| `GET` | `/api/v1/projects` | List all projects |
| `GET` | `/api/v1/projects/{id}` | Get a project by ID |
| `PUT` | `/api/v1/projects/{id}` | Fully replace a project |
| `PATCH` | `/api/v1/projects/{id}` | Partially update a project |
| `GET` | `/api/v1/projects/search?skill=Java` | Search projects by owner or member skill (case-insensitive) |
| `GET` | `/api/v1/projects/developer/{developerId}` | List projects owned by a developer |

**Request fields & statuses:**
- `POST` requires `title`, `description`, and `ownerId`; `status` is optional and defaults to `OPEN`.
- `PUT` requires `title`, `description`, `status`, and `ownerId`.
- Valid `status` values: `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`.
- `PATCH` leaves omitted fields unchanged, rejects explicit `null` for `title`, `description`, `status`, and `ownerId`, and rejects blank `title` or `description`. An empty body (`{}`) makes no changes.
- Unknown project IDs or owner IDs on `POST`, `GET /projects/{id}`, `PUT`, and `PATCH` return `404 Not Found` (`GET /projects/developer/{developerId}` returns `200 OK` with `[]` if none exist).

### Common Status Codes

| Status | Meaning |
|---|---|
| `200 OK` | Successful retrieval or update |
| `201 Created` | Resource created |
| `400 Bad Request` | Validation error or invalid update payload |
| `404 Not Found` | Resource or referenced developer not found |
| `409 Conflict` | Duplicate developer email, phone number, GitHub username, or LinkedIn URL |

## Tests

Run the automated test suite:

```sh
./mvnw test
```

Integration tests run against isolated in-memory H2 databases (`jdbc:h2:mem:...`), covering health/status endpoints, developer and project CRUD/validation/search/conflict/not-found cases, persistence after clearing the JPA persistence context, and Spring `ApplicationContext` restarts (`@DirtiesContext`).

---

**Assignment:** Spring Boot Lab – DevConnect API (Group B)  
**Author:** Eshika Kar (`25bcs10028`)
