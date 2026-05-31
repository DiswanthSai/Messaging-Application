# Comments and conventions (for contributors)

## Why comments are structured this way

This codebase is meant to stay approachable for beginners **and** for developers who open the repo months later. Comments focus on:

- **Intent and boundaries** — what a class is responsible for, and what it deliberately does *not* do.
- **Security-sensitive areas** — password hashing, JWT validation, and rules like “only the recipient updates message status.”
- **Domain vocabulary** — clarifying **user presence** (`users.lastSeen`) vs **message read time** (`messages.lastSeen` + `messages.status`).

We avoid restating obvious Java syntax line-by-line; we document **non-obvious behavior** and **cross-cutting flows**.

## Layering rules (short)

| Layer | Allowed | Avoid |
|-------|---------|--------|
| **Controller** | HTTP mapping, `@Valid`, delegating to services | Business rules, password logic, JWT parsing |
| **Service** | Transactions, domain rules, orchestrating repositories | Raw SQL in controllers |
| **Repository** | Queries and Spring Data methods | HTTP or security |
| **Entity** | JPA mapping | API-specific logic |

## Where to look first

- **Auth & JWT:** `com.messagingsystem.security` — `SecurityConfig`, `JwtAuthenticationFilter`, `JwtService`.
- **Accounts:** `AuthController`, `UserRegistrationService`, `CustomUserDetailsService`.
- **Chats:** `ConversationController`, `ConversationService`, `MessageService`.
- **Errors:** `GlobalExceptionHandler` — keeps HTTP responses consistent.

## Adding a new endpoint

1. Decide if it is **public** (add to `SecurityConfig` *and* `JwtAuthenticationFilter` public matchers if you bypass JWT early).
2. Put rules in a **service** method (`@Transactional` when you mutate data).
3. Return **DTOs**, not entities, from controllers when possible.
4. Extend this `readme/` folder if you introduce a new subsystem (e.g. WebSockets later).
