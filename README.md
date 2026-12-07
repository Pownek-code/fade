# Fade

> Working name — will change.

Fade is a collaborative place to save, point at, discuss and pass on knowledge from anywhere on the web — articles, videos, PDFs, code, posts — down to the **exact spot** that matters.

Save a video and point at 3:00–5:00. Highlight one paragraph of an article. Mark lines 40–55 of a GitHub file. Then add notes on top, pass it to a teammate, watch it together, let the best things rise in a public feed, and paste it into Discord or Slack where it shows up as the real content, not a bare link.

## Status

Early design. Nothing is built yet. See:

- [docs/VISION.md](docs/VISION.md) — what Fade is and why
- [docs/ROADMAP.md](docs/ROADMAP.md) — milestones M0–M9 and the stack
- [docs/FEATURES.md](docs/FEATURES.md) — the feature backlog ("feats"), built after the foundation
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — the core technical ideas
- [docs/LEARNING.md](docs/LEARNING.md) — the learning roadmap this project follows
- [docs/adr/](docs/adr/) — architecture decision records
  - [0001 — Record architecture decisions](docs/adr/0001-record-architecture-decisions.md)
  - [0002 — Use a monorepo](docs/adr/0002-monorepo.md)
  - [0003 — Next.js + TypeScript frontend](docs/adr/0003-frontend-nextjs.md)
  - [0004 — Java 21 + Spring Boot backend](docs/adr/0004-backend-java-spring-boot.md)
  - [0005 — PostgreSQL database](docs/adr/0005-database-postgresql.md)

## Run it locally

Only Docker is needed (OrbStack on a Mac).

```bash
cp .env.example .env        # once: your local settings (git-ignored)
docker compose up --build
```

| Service | URL |
|---|---|
| web (Next.js) | http://localhost:3000 — the landing page |
| api (Spring Boot) | http://localhost:8080/api/waitlist/count, Swagger UI at http://localhost:8080/swagger-ui.html |
| db (PostgreSQL 18) | `localhost:5432`, database/user/password from `.env` |

`docker compose down` stops everything and keeps the database; `docker compose down -v` also deletes it.

## Configuration

Everything that differs between environments is an **environment variable**, listed with an explanation in [`.env.example`](.env.example). The same Docker images run on a laptop and on the server; only `.env` changes. **No secret is ever committed**: `.env` is git-ignored.

| Variable | Used by |
|---|---|
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | db |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | api |
| `SPRING_PROFILES_ACTIVE` | api: `local` (Swagger UI + SQL logging) or `prod` (both off) |
| `API_URL` | web, server side only |

## Repository layout

```
fade/
├── apps/       deployable programs (api, web, …)   → apps/README.md
├── packages/   shared libraries                     → packages/README.md
└── docs/       vision, roadmap, ADRs, learning
```

## How this project is built

Fade is meant to reach company-level production quality and doubles as a learning project. Every technology choice gets written down as an ADR (why we chose it, what we gave up), and every phase has concepts to understand before code gets written.
