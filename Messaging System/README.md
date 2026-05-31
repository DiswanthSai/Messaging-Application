# Messaging System (Spring Boot)

Backend for a **one-to-one messaging** app: **JWT** authentication, user registration, direct conversations, messages, and delivery/read status.

## Documentation

All explanations for contributors live in **[`readme/`](readme/README.md)** (start at the index). There you will find:

- Architecture overview and how layers connect
- JWT and security flow
- REST API reference
- Database semantics (`users.lastSeen` vs `messages.status` / `messages.lastSeen`)
- Quick start with `curl`

Database ER and table narrative: [`docs/DB_DESIGN.md`](docs/DB_DESIGN.md).

## Configuration and secrets (before deploy)

Do **not** put production **database passwords** or **JWT signing keys** in files you push to git.

- **Committed** [`src/main/resources/application.properties`](src/main/resources/application.properties) reads secrets from **environment variables** (e.g. `JWT_SECRET`, `SPRING_DATASOURCE_PASSWORD`). See [`application.properties.example`](src/main/resources/application.properties.example).
- For local overrides without env vars, use **`application-local.properties`** (listed in [`.gitignore`](.gitignore) so it is not committed).
- Generate a JWT key: `openssl rand -hex 32` → set as `JWT_SECRET`.

**Example (shell):**

```bash
export JWT_SECRET="$(openssl rand -hex 32)"
export SPRING_DATASOURCE_USERNAME="your_db_user"
export SPRING_DATASOURCE_PASSWORD="your_db_password"
export SPRING_DATASOURCE_URL="jdbc:postgresql://host:5432/messages_db"
mvn spring-boot:run
```

## Run

Requires **PostgreSQL** and the env vars above. Redis is **not** required (auto-config is disabled).

```bash
mvn spring-boot:run
```

See [`docs/readme/00-quickstart.md`](docs/readme/00-quickstart.md) for API examples.
