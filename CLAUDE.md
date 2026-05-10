# Project: sample-project-for-pr-review-assistant

## Overview
Spring Boot 4.0.6 REST API project using Java 25. Provides a standards-compliant
CRUD API for User management, intended as a sample project for PR review assistant tooling.

## Tech Stack
| Layer | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.0.6 |
| Persistence | Spring Data JPA + Hibernate |
| Database | H2 (in-memory, dev) |
| Validation | Jakarta Bean Validation (spring-boot-starter-validation) |
| Boilerplate | Lombok |
| Build | Maven (mvnw wrapper) |

## Package Structure
```
com.example.sampleprojectforprreviewassistant
├── controller/         # REST controllers — thin, no business logic
│   └── UserController
├── service/            # Interfaces defining business operations
│   ├── UserService
│   └── impl/
│       └── UserServiceImpl
├── repository/         # Spring Data JPA repositories
│   └── UserRepository
├── entity/             # JPA entities mapped to DB tables
│   └── User
├── dto/                # Request/Response objects and API envelope
│   ├── UserRequest     # Inbound: validated input (all fields required)
│   ├── UserPatchRequest # Inbound: partial update input (all fields optional)
│   ├── UserResponse    # Outbound: safe projection
│   └── ApiResponse<T>  # Standard response envelope
├── mapper/             # Manual entity <-> DTO mapping (no MapStruct)
│   └── UserMapper
└── exception/          # Domain exceptions + global handler
    ├── UserNotFoundException
    ├── EmailAlreadyExistsException
    └── GlobalExceptionHandler
```

## REST API Endpoints
Base URL: `http://localhost:8080/api/v1`

| Method | Endpoint | Description | Success Status |
|--------|----------|-------------|----------------|
| POST | `/users` | Create a new user | 201 Created |
| GET | `/users` | List all users (paginated) | 200 OK |
| GET | `/users/{id}` | Get a user by ID | 200 OK |
| PUT | `/users/{id}` | Full update of a user | 200 OK |
| PATCH | `/users/{id}` | Partial update of a user | 200 OK |
| DELETE | `/users/{id}` | Delete a user | 204 No Content |

### Pagination (GET /users)
Query params: `page` (0-based), `size` (default 20), `sort` (e.g. `sort=email,asc`)

Example: `GET /api/v1/users?page=0&size=10&sort=lastName,asc`

## Standard Response Envelope
All endpoints (except DELETE) return:
```json
{
  "success": true,
  "message": "...",
  "data": { ... },
  "timestamp": "2026-04-24T10:00:00"
}
```
Validation errors (422) also populate `data` with a field→message map.

## Error HTTP Status Codes
| Status | Scenario |
|--------|----------|
| 422 Unprocessable Entity | Bean validation failure |
| 404 Not Found | User ID does not exist |
| 409 Conflict | Duplicate email |
| 500 Internal Server Error | Unexpected errors |

## User Entity Fields
| Field | Type | Constraints |
|-------|------|-------------|
| id | Long | Auto-generated PK |
| firstName | String | Required, max 100 chars |
| lastName | String | Required, max 100 chars |
| email | String | Required, valid email, unique |
| phoneNumber | String | Optional, validated format |
| createdAt | LocalDateTime | Auto-set on create |
| updatedAt | LocalDateTime | Auto-updated on save |

## Running the Application
```bash
./mvnw spring-boot:run
```
H2 console available at: `http://localhost:8080/h2-console`
JDBC URL: `jdbc:h2:mem:userdb`

## Running Tests
```bash
./mvnw test
```

## Design Decisions
- **Service interface + impl split**: enables easy mocking in tests and future swapping of implementations.
- **`@Transactional(readOnly = true)` on class**: reduces lock overhead for reads; overridden to `@Transactional` on write methods.
- **Manual mapper (no MapStruct)**: keeps the dependency footprint small for a sample project.
- **`ApiResponse<T>` envelope**: provides a consistent shape for all responses, including errors.
- **422 for validation errors** (not 400): RFC 9110 semantics — the request was syntactically valid but semantically incorrect.
- **DELETE returns 204 (no body)**: idiomatic REST; no envelope wrapper needed.
- **PATCH vs PUT**: `PUT /users/{id}` requires all fields (full replacement); `PATCH /users/{id}` accepts any subset of fields and only updates those provided. Email uniqueness is checked only when email is included in the patch body.
