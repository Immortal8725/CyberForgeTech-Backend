# CyberForgeTech platform

Spring Boot 4 / Spring Modulith API for CyberForgeTech. One deploy, four modules, PostgreSQL schemas per module.

| Module | Schema | Owns |
| --- | --- | --- |
| `leads` | `leads` | Discovery, audit, waitlist, estimator, pilot submissions |
| `identity` | `identity` | Portal sessions (`CFT_SESSION` HttpOnly cookie) |
| `workspace` | `workspace` | Engagement milestones, tickets, AES-GCM vault |
| `ops` | — | `/api/system-status` and actuator health |

Public site (Next.js BFF) lives separately. This service listens on **18447**.

## Run

Java 21 and PostgreSQL 16.

```bash
sudo pg_ctlcluster 16 main start
sudo -u postgres createuser -P cft        # local password: cft_local
sudo -u postgres createdb -O cft cyberforgetech

./mvnw spring-boot:run
```

- API: http://127.0.0.1:18447
- Health: http://127.0.0.1:18447/actuator/health
- Status: http://127.0.0.1:18447/api/system-status

Portal demo: `ops@client.example` / `forge-demo`.

Override datasource or secrets with env vars (`CFT_DATABASE_URL`, `CFT_DATABASE_USER`, `CFT_DATABASE_PASSWORD`, `CFT_PORTAL_PASSWORD`, `CFT_VAULT_KEY`). See `.env.example`.

## HTTP

- `POST /api/leads` — `{ kind, name, email, company, industry, notes, slot }`
- `POST /api/estimator` — scope note + estimate JSON
- `POST /api/auth/login` — `{ email, password }` sets `CFT_SESSION`
- `GET /api/auth/me`
- `POST /api/auth/logout`
- `GET /api/workspace` — cookie required
- `POST /api/workspace/tickets` — `{ title }`
- `POST /api/workspace/vault` — `{ name, value }` (value encrypted, never returned)
- `GET /api/system-status`
