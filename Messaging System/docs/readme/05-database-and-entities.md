# Database and entities

The canonical narrative description lives in [docs/DB_DESIGN.md](../docs/DB_DESIGN.md). This file highlights how **runtime behavior** maps to columns.

## Tables (summary)

| Table | Role |
|-------|------|
| `users` | Profile + `phoneNo` (unique) + `lastSeen` (**presence**: last online / last app use). |
| `user_credentials` | One row per user; **password hash**; PK = `userId` (same as `users.userId`). |
| `conversations` | A chat thread; for this MVP we use it for **direct (1:1)** chats only. |
| `conversation_participants` | Who is in which conversation; unique `(conversation_id, user_id)`. |
| `messages` | Message text, sender, conversation, timestamps, **status**, **message read time**. |

## `users.lastSeen` (presence)

- Meaning: **last time the user used the app** / was treated as online.
- Updated by application logic (e.g. after successful authentication on API calls, or a dedicated heartbeat endpoint).
- **Not** the same as “when a specific message was read.”

## `messages.status`

- Enum-style values such as: `SENT`, `DELIVERED`, `SEEN`.
- Describes **delivery/read state of that message**.

## `messages.lastSeen` (read timestamp on the message)

- **Decision for this project:** store the **timestamp when the message was read** — set when `status` is updated to **`SEEN`** (typically by the **recipient**).
- Different name from `users.lastSeen` on purpose; in a future refactor the column could be renamed to `read_at` in the database for extra clarity.

## Direct (1:1) conversation rule

A direct chat between User A and User B should use a conversation that has **exactly two** rows in `conversation_participants`: one for A, one for B. The “find or create” service must not reuse a group-sized conversation unless you add **conversation type** later.

## Useful indexes (later)

For large histories, an index on `(conversation_id, sent_at)` speeds up “load messages in this chat ordered by time.”
