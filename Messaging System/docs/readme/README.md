# Messaging System — documentation index

This folder explains how the project is structured, how authentication works, how REST APIs fit together, and how that maps to the database.

**Implemented in this repo:** JWT login, registration, direct (1:1) conversations, send/list messages, and recipient-side status updates (`DELIVERED` / `SEEN`) with read timestamps on messages.

**Start here**

| Document | What it covers |
|----------|----------------|
| [00-quickstart.md](00-quickstart.md) | Run locally, `curl` examples, prerequisites. |
| [01-overview.md](01-overview.md) | Goals, tech stack, request flow (high level). |
| [02-authentication-and-jwt.md](02-authentication-and-jwt.md) | Registration, login, JWT, Spring Security filter chain. |
| [03-rest-api.md](03-rest-api.md) | Endpoints, request/response shapes, status rules. |
| [04-packages-and-classes.md](04-packages-and-classes.md) | Java packages and main classes (when implemented). |
| [05-database-and-entities.md](05-database-and-entities.md) | Tables, relationships, `users.lastSeen` vs `messages.status` / `messages.lastSeen`. |
| [06-how-it-fits-together.md](06-how-it-fits-together.md) | Sequence: register → login → JWT → conversations → messages. |
| [07-comments-and-conventions.md](07-comments-and-conventions.md) | How code comments and layers are organized for future contributors. |

**Related**

- [Database design (ER and tables)](../docs/DB_DESIGN.md) — canonical schema description.
- [Application config](../src/main/resources/application.properties) — datasource, JPA, JWT secret/expiry, Redis auto-config disabled for local dev.

**Contributing**

See [07-comments-and-conventions.md](07-comments-and-conventions.md). Prefer short class-level Javadoc on security and services explaining *why*, not only *what*.
