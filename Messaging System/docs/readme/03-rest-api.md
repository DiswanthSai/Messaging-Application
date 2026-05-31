# REST API (implemented contract)

Base URL assumes no servlet context path (e.g. `http://localhost:8080`). Adjust if you configure a context path.

Controllers live under `com.messagingsystem.controller` (`AuthController`, `ConversationController`).

## Public endpoints (no JWT)

### Register

`POST /register`

**Request body (JSON)**

| Field | Type | Notes |
|-------|------|--------|
| `name` | string | Display name |
| `phoneNo` | string | Unique login identifier |
| `password` | string | Plain text over HTTPS in production |

**Responses**

- `201` / `200`: created (exact status code is an implementation choice; prefer `201 Created`).
- `409` or `400`: duplicate phone or validation error.

### Login

`POST /auth/login`

**Request body**

| Field | Type |
|-------|------|
| `phoneNo` | string |
| `password` | string |

**Response (JSON)**

| Field | Type | Notes |
|-------|------|--------|
| `token` | string | JWT |
| `tokenType` | string | e.g. `Bearer` |
| `userId` | number | Optional convenience |
| `phoneNo` | string | Optional convenience |

**Errors**

- `401`: bad credentials.

---

## Protected endpoints (require `Authorization: Bearer <jwt>`)

### Create or get direct (1:1) conversation

`POST /conversations/direct`

**Body**

| Field | Type | Notes |
|-------|------|--------|
| `otherUserId` | number | The other user’s `userId` |

**Behavior**

- Caller must be authenticated.
- If a conversation already exists with **exactly these two participants** and **no one else**, return that conversation id.
- Otherwise create `conversations` plus two `conversation_participants` rows.

**Response**

- JSON with `conversationId` (and optionally metadata).

### Send a message

`POST /conversations/{conversationId}/messages`

**Body**

| Field | Type |
|-------|------|
| `text` | string |

**Behavior**

- Caller must be a **participant** of `conversationId`.
- Inserts a row in `messages` with `sender_id` = current user, `sentAt` = now, `status` = `SENT`.

### List messages

`GET /conversations/{conversationId}/messages?page=0&size=20`

**Behavior**

- Caller must be a participant.
- Returns messages ordered by time (usually **newest first** or **oldest first** — pick one and document it consistently).

### Update message status (recipient)

`PATCH /conversations/{conversationId}/messages/{messageId}/status`

**Body**

| Field | Type | Notes |
|-------|------|--------|
| `status` | string | `DELIVERED` or `SEEN` |

**Rules**

- Only a **participant who is not the sender** should advance status (the **recipient**).
- When status becomes **`SEEN`**, set **`messages.lastSeen`** to the **current timestamp** (read time).
- Valid transitions should be enforced in code (e.g. do not go from `SENT` straight to `SEEN` if you require `DELIVERED` — MVP may allow flexible updates; document the rule you choose).

---

## HTTP status conventions (recommended)

| Situation | Code |
|-----------|------|
| Success, body returned | `200` |
| Resource created | `201` |
| Bad input / validation | `400` |
| Unauthorized (missing/invalid JWT) | `401` |
| Forbidden (e.g. not a participant) | `403` |
| Not found | `404` |
| Conflict (duplicate phone) | `409` |
