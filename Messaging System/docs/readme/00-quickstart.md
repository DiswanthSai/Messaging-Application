# Quick start (local)

## Prerequisites

- **Java 17**
- **Maven**
- **PostgreSQL** — create a database and set **`SPRING_DATASOURCE_URL`**, **`SPRING_DATASOURCE_USERNAME`**, **`SPRING_DATASOURCE_PASSWORD`**, and **`JWT_SECRET`** (see root [`README.md`](../../README.md)). Do not commit real secrets; use env vars or a local `application-local.properties` (gitignored).
- **Redis** is **not** required for startup: Redis auto-configuration is disabled so the app runs without a Redis server.

Before running, set at least:

```bash
export JWT_SECRET="$(openssl rand -hex 32)"
export SPRING_DATASOURCE_USERNAME="your_user"
export SPRING_DATASOURCE_PASSWORD="your_password"
```

## Run

```bash
cd "/path/to/Messaging System"
mvn spring-boot:run
```

Default port: **8080** (unless you set `server.port`).

## Try the API with `curl`

**1. Register two users**

```bash
curl -s -X POST http://localhost:8080/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Dhurandhar","phoneNo":"+10000000001","password":"secret1"}'

curl -s -X POST http://localhost:8080/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Salaar","phoneNo":"+10000000002","password":"secret2"}'
```

**2. Log in as Dhurandhar and save the JWT**

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"phoneNo":"+10000000001","password":"secret1"}' | jq -r .token)
echo "$TOKEN"
```

(Install [`jq`](https://jqlang.org/) or copy `token` from the JSON manually.)

**3. Open a direct chat with Salaar** (`otherUserId` must be Salaar’s `userId` from the database or from Salaar’s login response — here assumed `2`)

```bash
curl -s -X POST http://localhost:8080/conversations/direct \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"otherUserId":2}'
```

**4. Send and list messages**

```bash
CONV=1   # replace with conversationId from the previous response

curl -s -X POST "http://localhost:8080/conversations/$CONV/messages" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"text":"Hello Salaar!"}'

curl -s "http://localhost:8080/conversations/$CONV/messages?page=0&size=20" \
  -H "Authorization: Bearer $TOKEN"
```

**5. Salaar marks delivery / read** (log in as Salaar, use his token and the same `conversationId` / `messageId`)

```bash
SALAAR_TOKEN=...  # from Salaar's login
MSG_ID=1     # from list response

curl -s -X PATCH "http://localhost:8080/conversations/$CONV/messages/$MSG_ID/status" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $SALAAR_TOKEN" \
  -d '{"status":"SEEN"}'
```

When status is `SEEN`, the server sets `messages.lastSeen` to the read timestamp.
