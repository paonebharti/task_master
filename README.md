# TaskMaster — Collaborative Task Tracking System

A Spring Boot backend for team task tracking: JWT-based auth, task CRUD with
filtering/sorting/search, team creation & membership, and comments/attachments
on tasks.

## Stack
- Java 17, Spring Boot 4.1 (Web, Data JPA, Security, Validation)
- PostgreSQL (H2 in-memory available for zero-setup local runs)
- JWT auth (jjwt), BCrypt password hashing
- Maven

## Quick start (no Postgres install needed)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

App starts on `http://localhost:8080`. Data resets on restart (in-memory).

## Running with PostgreSQL

```bash
docker compose up -d          # starts Postgres on localhost:5432
mvn spring-boot:run
```

Connection details are in `src/main/resources/application.properties`
(`taskmaster` / `postgres` / `postgres`) — adjust as needed. Tables are
created automatically via `spring.jpa.hibernate.ddl-auto=update`.

## Authentication

Register or log in to get a JWT, then send it as `Authorization: Bearer <token>`
on every other request.

```bash
curl -X POST localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Ada Lovelace","email":"ada@example.com","password":"secret123"}'

curl -X POST localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"ada@example.com","password":"secret123"}'
```

## API Overview

### Auth
| Method | Path | Description |
|---|---|---|
| POST | `/api/auth/register` | Create account, returns JWT |
| POST | `/api/auth/login` | Log in, returns JWT |

### Users
| Method | Path | Description |
|---|---|---|
| GET | `/api/users/me` | Current user's profile |
| PUT | `/api/users/me` | Update profile (name) |

### Teams
| Method | Path | Description |
|---|---|---|
| POST | `/api/teams` | Create a team (creator becomes owner) |
| GET | `/api/teams` | List my teams |
| GET | `/api/teams/{id}` | Team details + members |
| POST | `/api/teams/{id}/members` | Add an existing user by email (owner only) |

### Tasks
| Method | Path | Description |
|---|---|---|
| POST | `/api/tasks` | Create task (optionally attach `teamId` / `assigneeId`) |
| GET | `/api/tasks?status=&teamId=&search=&sortBy=&direction=` | List tasks visible to me, filtered/sorted/searched |
| GET | `/api/tasks/{id}` | Task details |
| PUT | `/api/tasks/{id}` | Update title/description/dueDate/status/assignee |
| PATCH | `/api/tasks/{id}/complete` | Mark task completed |
| POST | `/api/tasks/{id}/assign` | Assign task to a user |
| DELETE | `/api/tasks/{id}` | Delete task (creator only) |

`sortBy` accepts `dueDate`, `createdAt`, `title`, `status`; `direction` is `asc`/`desc`.

### Comments & Attachments
| Method | Path | Description |
|---|---|---|
| POST / GET | `/api/tasks/{taskId}/comments` | Add / list comments |
| POST / GET | `/api/tasks/{taskId}/attachments` | Add / list attachments |

Attachments are stored as metadata (`filename` + `url`) rather than raw file
bytes — point `url` at wherever the file actually lives (S3, a CDN, etc.).

## Access control

A task is visible/editable by its creator, its assignee, or any member of the
team it belongs to. Only the creator can delete a task. Only a team's owner
can add members.

## Not implemented (flagged as optional in the brief)

- Real-time updates/notifications (WebSockets/SSE)
- AI-generated task descriptions/summaries

Both are natural follow-ups once the core CRUD/auth/collaboration surface is
solid — happy to add either if time allows.

## Project structure

```
src/main/java/com/taskmaster/
├── config/       Spring Security config
├── controller/   REST controllers
├── dto/          Request/response records
├── entity/       JPA entities
├── exception/    Custom exceptions + global handler
├── repository/   Spring Data JPA repositories
├── security/     JWT filter/util, UserDetailsService
└── service/      Business logic
```
