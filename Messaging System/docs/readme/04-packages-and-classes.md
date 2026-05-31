# Packages and classes (map for developers)

Package root: `com.messagingsystem`

## Typical layout after full implementation

| Package / area | Responsibility |
|----------------|----------------|
| `...` (root) | `MessagingSystem.java` — Spring Boot entry point |
| `controller` | REST controllers: auth, conversations, messages |
| `service` | Business logic: registration, JWT-unaware domain rules, messaging |
| `repository` | Spring Data JPA interfaces |
| `entity` | JPA entities mapped to PostgreSQL tables |
| `dto` | Request/response JSON models (no JPA annotations on DTOs) |
| `security` | `SecurityConfig`, `JwtAuthenticationFilter`, `JwtService`, optional `UserPresenceFilter` |
| `exception` | `@ControllerAdvice` / `@RestControllerAdvice` for consistent error JSON |

## Key classes (names may vary slightly)

- **`SecurityConfig`**: defines which URLs are public, registers JWT filter, sets `AuthenticationManager` bean, `PasswordEncoder`.
- **`JwtService`**: create and validate JWTs; read `subject` / claims.
- **`JwtAuthenticationFilter`**: reads `Authorization` header, validates token, populates `SecurityContext`.
- **`CustomUserDetailsService`**: loads user by `phoneNo` for login and JWT validation; returns Spring Security `UserDetails` with **encoded** password from DB.
- **`UserRegistrationService`**: validates uniqueness, hashes password, saves `UserEntity` + `UserCredentialsEntity` in one transaction.
- **`ConversationService`**: find-or-create **direct** conversation between two user ids; membership checks.
- **`MessageService`**: send message, list with pagination, update status + `messages.lastSeen` on `SEEN`.

## Repositories

- **`UserRepo`**: `findByPhoneNo`, optional fetch-join query for credentials.
- **`ConversationRepo`**: CRUD + query to find a **direct** conversation between two users (exactly two participants).
- **`ConversationParticipantsRepo`**: existence checks `(conversationId, userId)`.
- **`MessagesRepo`**: `findBy...ConversationId...` with `Pageable`, ordered by `sentAt`.

## Configuration properties (examples)

In `application.properties`:

- `jwt.secret` — long random string (HS256 needs sufficient length; follow JJWT docs).
- `jwt.expiration-ms` — token lifetime.

**Do not commit real production secrets**; use environment variables or a secrets manager in deployment.
