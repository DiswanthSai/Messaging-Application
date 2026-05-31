# Authentication and JWT

## Registration

- **Endpoint** (typical): `POST /register`
- **Body**: JSON with at least `name`, `phoneNo`, `password`
- **Behavior**:
  - `phoneNo` must be **unique** (one account per phone).
  - Password is stored **hashed** (BCrypt) in `user_credentials`, not in plain text.
  - `UserEntity` and `UserCredentialsEntity` are linked with a **shared primary key** (`@MapsId`): the credential row’s id equals `users.userId`.

## Login

- **Endpoint** (typical): `POST /auth/login`
- **Body**: `phoneNo`, `password`
- **Behavior**:
  - Spring Security’s `AuthenticationManager` checks the password against the stored hash (via `UserDetailsService`).
  - On success, the server issues a **JWT** containing at least:
    - **Subject**: phone number (used as the “username” for `UserDetails`), and/or
    - **Claim**: `userId` for quick access without a DB round-trip on each request (implementation choice).

## JWT usage on protected routes

1. Client sends `Authorization: Bearer <token>`.
2. A **`JwtAuthenticationFilter`** runs **before** the standard username/password filter.
3. If the path is **public** (`/register`, `/auth/login`), the filter skips JWT processing.
4. Otherwise the filter parses the token, validates signature and expiry, loads `UserDetails` (or builds an authenticated principal), and sets `SecurityContextHolder`.
5. Controllers receive the current user via `SecurityContext` or `@AuthenticationPrincipal`.

## Password encoding

- **Never** store raw passwords.
- Use **`BCryptPasswordEncoder`** (Spring Security) when saving credentials and when verifying login.

## Spring Security configuration (conceptual)

- **CSRF** is often **disabled** for stateless JWT APIs (clients do not use browser cookies for session).
- **Session creation policy**: `STATELESS` (no server-side HTTP session).
- **`authorizeHttpRequests`**: permit register and login **without** authentication; all other API paths require authentication.

## Updating “last online” (`users.lastSeen`)

For a simple MVP, a **`UserPresenceFilter`** (or equivalent) can run **after** successful JWT authentication and update `users.lastSeen` to “now” so other users see approximate online activity. Production systems often **throttle** this (not every request) to reduce database writes.
