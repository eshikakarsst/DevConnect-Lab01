# DevConnect – Developer & Project Management API

## 1. Project Overview

DevConnect is a Spring Boot REST API designed to manage developer profiles, skills, and projects.

The application allows users to:
- Create, retrieve, update and manage developer profiles.
- Add skills to developers.
- Search developers based on their skills.
- Create and manage projects.
- Associate projects with developer owners.
- Search projects using developer and member skills.
- Retrieve projects associated with a particular developer.

The application follows a layered architecture and uses Data Transfer Objects (DTOs) to separate API request/response data from database entities.

**Assignment:** Spring Boot Lab – Group B  
**Author:** Eshika Kar  (25BCS10028)
**GitHub Repository:** https://github.com/eshikakarsst/DevConnect-Lab01

---

## 2. Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot 4.1.2 | Backend framework |
| Spring Web MVC | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | ORM and entity management |
| PostgreSQL | Production/development database |
| H2 Database | Testing database |
| Jakarta Validation | Request validation |
| Maven | Dependency and build management |
| JUnit 5 | Automated testing |

---

## 3. Project Architecture

The application follows a layered architecture.

### Layers

1. **Controller Layer:** Handles HTTP requests and responses.
2. **Service Layer:** Contains business logic and application operations.
3. **Repository Layer:** Communicates with the database using Spring Data JPA.
4. **Model Layer:** Contains JPA entities representing database tables.
5. **DTO Layer:** Transfers data between the API and application layers.

### Project Structure

```text
DevConnect/
│
├── src/
│   ├── main/
│   │   ├── java/com/devconnect/DevConnect/
│   │   │
│   │   ├── controller/
│   │   │   ├── DeveloperController.java
│   │   │   ├── ProjectController.java
│   │   │   └── HealthController.java
│   │   │
│   │   ├── dto/
│   │   │   ├── developer/
│   │   │   └── project/
│   │   │
│   │   ├── model/
│   │   │   ├── Developer.java
│   │   │   ├── Skill.java
│   │   │   ├── Project.java
│   │   │   ├── ProjectMember.java
│   │   │   ├── ProjectStatus.java
│   │   │   └── MemberRole.java
│   │   │
│   │   ├── repository/
│   │   │   ├── DeveloperRepository.java
│   │   │   ├── ProjectRepository.java
│   │   │   └── SkillRepository.java
│   │   │
│   │   ├── service/
│   │   │   ├── DeveloperService.java
│   │   │   ├── ProjectService.java
│   │   │   └── Impl/
│   │   │
│   │   └── DevConnectApplication.java
│   │
│   └── test/
│       └── java/com/devconnect/DevConnect/
│           ├── DeveloperControllerTests.java
│           ├── ProjectControllerTests.java
│           ├── HealthControllerTests.java
│           └── PersistenceAcrossRestartTests.java
│
├── .mvn/
├── mvnw
├── mvnw.cmd
├── pom.xml
├── .gitignore
└── README.md
```

---

## 4. Database Design

The application uses PostgreSQL as its primary database.

### Main Entities

**Developer**
- Stores developer profile information.
- Contains name, email, phone number, bio, experience and social profile details.
- Has a relationship with skills and projects.

**Skill**
- Stores developer skills.
- Supports skill-based searching.

**Project**
- Stores project information.
- Contains title, description, status and owner information.

**ProjectMember**
- Represents the association between projects and their members.
- Stores membership information and member roles.

### Entity Relationships

- Developer and Skill: Many-to-Many.
- Developer and Project: One-to-Many through project ownership.
- Project and Developer: Many-to-Many through ProjectMember.

---

## 5. Database Configuration

The application uses environment variables for database credentials.

Create a PostgreSQL database:

```sql
CREATE DATABASE devconnectB;
```

Configure the database connection in the terminal:

```bash
export DB_URL='jdbc:postgresql://localhost:5432/devconnectB'
export DB_USERNAME='your_database_username'
export DB_PASSWORD='your_database_password'
```

The credentials are not stored in the source code.

Hibernate manages the development database schema using the configured JPA settings.

---

## 6. How to Run the Application

### Prerequisites

- Java 17 or later
- PostgreSQL
- Git
- Maven (optional, since Maven Wrapper is included)

### Step 1: Clone the repository

```bash
git clone https://github.com/eshikakarsst/DevConnect-Lab01.git
```

### Step 2: Navigate into the project

```bash
cd DevConnect-Lab01
```

### Step 3: Configure database environment variables

```bash
export DB_URL='jdbc:postgresql://localhost:5432/devconnectB'
export DB_USERNAME='your_database_username'
export DB_PASSWORD='your_database_password'
```

### Step 4: Run the application

```bash
./mvnw spring-boot:run
```

The application starts at:

```text
http://localhost:8080
```

---

## 7. API Documentation

All Developer and Project endpoints use the base path:

```text
/api/v1
```

### 7.1 Health and Status APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/health` | Checks application health |
| GET | `/api/v1/status` | Returns application status |

### 7.2 Developer APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/developers` | Create a developer |
| GET | `/api/v1/developers` | Retrieve all developers |
| GET | `/api/v1/developers/{id}` | Retrieve developer by ID |
| PUT | `/api/v1/developers/{id}` | Replace developer details |
| PATCH | `/api/v1/developers/{id}` | Partially update developer details |
| GET | `/api/v1/developers/search?skill=Java` | Search developers by skill |
| POST | `/api/v1/developers/{id}/skills` | Add a skill to a developer |

#### Create Developer

**POST** `/api/v1/developers`

Request body:

```json
{
  "name": "Rahul Sharma",
  "email": "rahul@example.com",
  "phoneNumber": "9876543210",
  "bio": "Backend developer interested in Java and Spring Boot.",
  "yearsOfExperience": 2.0,
  "gitHubUrl": "rahulsharma",
  "linkedInUrl": "https://linkedin.com/in/rahulsharma"
}
```

Expected response: `201 Created`

#### Get All Developers

**GET** `/api/v1/developers`

#### Get Developer by ID

**GET** `/api/v1/developers/1`

#### Update Developer

**PUT** `/api/v1/developers/1`

PUT replaces the developer profile using the supplied request fields.

#### Partially Update Developer

**PATCH** `/api/v1/developers/1`

Example request:

```json
{
  "city": "Bangalore"
}
```

PATCH updates only the supplied fields.

#### Search Developers by Skill

**GET** `/api/v1/developers/search?skill=Java`

Returns developers matching the specified skill.

#### Add Skill to Developer

**POST** `/api/v1/developers/1/skills`

Request body:

```json
{
  "name": "Java",
  "category": "Programming Language"
}
```

Expected response: `200 OK` when the developer is found.

---

### 7.3 Project APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/projects` | Create a project |
| GET | `/api/v1/projects` | Retrieve all projects |
| GET | `/api/v1/projects/{id}` | Retrieve project by ID |
| PUT | `/api/v1/projects/{id}` | Replace project details |
| PATCH | `/api/v1/projects/{id}` | Partially update project |
| GET | `/api/v1/projects/search?skill=Java` | Search projects by skill |
| GET | `/api/v1/projects/developer/{developerId}` | Retrieve projects owned by a developer |

#### Create Project

**POST** `/api/v1/projects`

Request body:

```json
{
  "title": "DevConnect",
  "description": "A platform for connecting developers and managing projects.",
  "status": "OPEN",
  "ownerId": 1
}
```

Expected response: `201 Created`

The `status` field is optional during creation and defaults to `OPEN`.

#### Get All Projects

**GET** `/api/v1/projects`

#### Get Project by ID

**GET** `/api/v1/projects/1`

#### Update Project

**PUT** `/api/v1/projects/1`

Request body:

```json
{
  "title": "DevConnect Updated",
  "description": "An updated developer management platform.",
  "status": "IN_PROGRESS",
  "ownerId": 1
}
```

#### Partially Update Project

**PATCH** `/api/v1/projects/1`

Example request:

```json
{
  "title": "DevConnect Version 2"
}
```

#### Search Projects by Skill

**GET** `/api/v1/projects/search?skill=Java`

Searches projects based on the skills of their owners or members.

#### Get Projects by Developer ID

**GET** `/api/v1/projects/developer/1`

Returns projects owned by the specified developer.

---

## 8. Validation and Business Rules

### Developer Validation

- Name is required and must contain 2–100 characters.
- Email must be valid.
- Phone number must contain exactly 10 digits.
- Bio is required and cannot exceed 2000 characters.
- Years of experience must be between 0 and 60.
- GitHub username must follow the supported username format.
- LinkedIn URL cannot exceed 255 characters.

### Developer Update Behaviour

**PUT**
- Replaces the supplied profile fields.
- Omitted GitHub and LinkedIn values are cleared.
- Does not modify city or skills.

**PATCH**
- Updates only the supplied fields.
- Omitted fields remain unchanged.
- Required fields cannot be explicitly cleared.
- Optional fields such as city, GitHub URL, LinkedIn URL and years of experience can be cleared using null.

### Project Validation

- Title is required.
- Description is required.
- Owner ID is required.
- Project status must be a valid enum value.

Supported project statuses:

```text
OPEN
IN_PROGRESS
COMPLETED
CANCELLED
```

### Project Update Behaviour

**PUT**
- Requires title, description, status and owner ID.

**PATCH**
- Updates only supplied fields.
- Omitted fields remain unchanged.
- Required project fields cannot be explicitly set to null.
- Blank title and description values are rejected.
- An empty JSON object makes no changes.

### Duplicate and Not Found Handling

- Duplicate developer email, phone number, GitHub username or LinkedIn URL returns `409 Conflict`.
- Missing developer or project resources return `404 Not Found` where applicable.
- A missing developer in the projects-by-developer search returns an empty list with `200 OK`.

---

## 9. HTTP Status Codes

| Status Code | Description |
|---|---|
| 200 OK | Request successful |
| 201 Created | Resource successfully created |
| 400 Bad Request | Invalid request or validation failure |
| 404 Not Found | Requested resource does not exist |
| 409 Conflict | Duplicate developer information |

---

## 10. Testing

The project includes automated integration tests using JUnit 5 and Spring Boot testing support.

The test database uses H2 in-memory databases to isolate test execution from the PostgreSQL development database.

### Run Tests

Execute:

```bash
./mvnw test
```

### Test Coverage

The test suite includes:

- Health and application status endpoints.
- Developer creation and retrieval.
- Developer PUT and PATCH operations.
- Developer validation and duplicate handling.
- Developer skill-based search.
- Project creation and retrieval.
- Project PUT and PATCH operations.
- Project validation and not-found handling.
- Project skill-based search.
- Retrieving projects by developer ID.
- Persistence after clearing the JPA persistence context.
- Persistence across Spring ApplicationContext restarts.

---

## 11. Postman Testing Checklist

The following checklist can be used to verify the API manually.

### Developer APIs

- [ ] Create a developer with valid details.
- [ ] Retrieve all developers.
- [ ] Retrieve a developer by ID.
- [ ] Update a developer using PUT.
- [ ] Partially update a developer using PATCH.
- [ ] Search developers by skill.
- [ ] Add a skill to a developer.
- [ ] Verify validation with invalid email or phone number.
- [ ] Verify duplicate developer information returns 409.
- [ ] Verify an unknown developer ID returns 404.

### Project APIs

- [ ] Create a project with a valid owner ID.
- [ ] Retrieve all projects.
- [ ] Retrieve a project by ID.
- [ ] Update a project using PUT.
- [ ] Partially update a project using PATCH.
- [ ] Search projects by skill.
- [ ] Retrieve projects by developer ID.
- [ ] Verify invalid project status is rejected.
- [ ] Verify missing project IDs return 404.
- [ ] Verify an invalid owner ID is rejected.

### Health APIs

- [ ] Verify `/health`.
- [ ] Verify `/api/v1/status`.

---

## 12. Important Notes

- PostgreSQL is used for the main application database.
- H2 is used for automated tests.
- Database credentials are supplied through environment variables.
- DTOs are used to separate API data from persistence entities.
- The application follows a layered architecture.
- The Maven Wrapper is included for convenient project execution.

---

## 13. Repository

**GitHub:**  
https://github.com/eshikakarsst/DevConnect-Lab01

**Branch:** `main`

---

**Spring Boot Lab – Group B**  
**DevConnect – Developer & Project Management API**

Developed by Eshika Kar (25BCS10028).
