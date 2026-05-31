# Overview

## What this application is

A backend built with **Spring Boot 3**, **Spring Security**, **JWT** (stateless authentication), **Spring Data JPA**, and **PostgreSQL**.

Users can:

1. **Register** with name, phone number, and password.
2. **Log in** and receive a **JWT** used on later requests.
3. **Open or reuse a direct conversation** with another user.
4. **Send messages** and **list** them with pagination.
5. **Update message status** (`DELIVERED`, `SEEN`) as the **recipient**; when a message becomes `SEEN`, store **when it was read** in `messages.lastSeen` (read timestamp).

## Tech stack (intended)

| Layer | Technology |
|-------|------------|
| HTTP API | Spring Web (`@RestController`) |
| Security | Spring Security, BCrypt passwords, JWT bearer tokens |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Optional | Redis is on the classpath for future use (not required for the MVP APIs) |

## Stateless sessions

The API is **stateless**: the server does not keep HTTP sessions for logged-in users. Each request (except public ones like register/login) sends:

```http
Authorization: Bearer <jwt>
```

The server validates the JWT, restores the **principal** (authenticated user), and runs the controller logic.

## User “last seen” vs message fields

These are **different concepts** (see [05-database-and-entities.md](05-database-and-entities.md)):

- **`users.lastSeen`** — last time the user was **online** / **used the app** (presence).
- **`messages.status`** — message pipeline: `SENT` → `DELIVERED` → `SEEN`.
- **`messages.lastSeen`** — **timestamp when the message was read** (set when status becomes `SEEN`), not the same as user presence.
