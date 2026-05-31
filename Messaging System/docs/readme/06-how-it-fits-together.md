# How everything fits together

## End-to-end flow

```mermaid
sequenceDiagram
    participant Client
    participant Auth as AuthController
    participant Sec as SecurityFilters
    participant Conv as ConversationController
    participant Msg as MessageController
    participant DB as PostgreSQL

    Note over Client,DB: First time user
    Client->>Auth: POST /register
    Auth->>DB: INSERT users + user_credentials
    Auth-->>Client: success

    Note over Client,DB: Login
    Client->>Auth: POST /auth/login
    Auth->>DB: load user by phone, verify hash
    Auth-->>Client: JWT

    Note over Client,DB: Authenticated API
    Client->>Sec: API call + Bearer JWT
    Sec->>Sec: JwtAuthenticationFilter validates token
    Sec->>Sec: Optional presence update users.lastSeen
    Sec->>Conv: SecurityContext has user
    Conv->>DB: find or create direct conversation
    Conv-->>Client: conversationId

    Client->>Msg: POST message / GET list / PATCH status
    Msg->>DB: messages CRUD + rules
    Msg-->>Client: JSON
```

## Layering

1. **Controller** — HTTP mapping, validation (`@Valid`), HTTP status codes, no business rules beyond simple checks.
2. **Service** — Rules: “only participants can read messages,” “only recipient can mark SEEN,” “direct chat = exactly two participants.”
3. **Repository** — Queries and `save`; keep complex JPQL here or in the service via well-named methods.
4. **Entity** — JPA mapping only; avoid putting HTTP or JWT logic in entities.

## Error handling

A global **`@RestControllerAdvice`** can turn exceptions (`IllegalArgumentException`, `EntityNotFoundException`, validation errors) into consistent JSON `{ "message": "...", "status": 400 }` so clients and future mobile apps behave predictably.

## Configuration

- **Datasource** and **JPA** (`ddl-auto`, SQL logging) live in `application.properties`.
- **JWT secret and expiry** should also live there (or in environment-specific profiles) once implemented.
