# Roadmap

First a solid, working web app (accounts, profiles, notes, saving, search, sharing, production operations), then the feats in [FEATURES.md](FEATURES.md) that make Fade different.

Each milestone ends with something **working that can be shown**, and introduces the engineering practices a large company would use, at the moment the project actually needs them. Milestones map 1:1 to [GitHub milestones](https://github.com/Pownek-code/fade/milestones). The concepts to learn in each are in [LEARNING.md](LEARNING.md).

## Stack

| Layer | Choice | ADR |
|---|---|---|
| Frontend | Next.js + TypeScript | [0003](adr/0003-frontend-nextjs.md) |
| Backend | Java 21 + Spring Boot, Gradle | [0004](adr/0004-backend-java-spring-boot.md) |
| Backend (learning) | Plain Java API first, JDK only (`apps/api-plain`) | [0006](adr/0006-plain-java-api-first.md) |
| Database | PostgreSQL, Flyway migrations | [0005](adr/0005-database-postgresql.md) |
| Reverse proxy | nginx + certbot (Let's Encrypt), proposed — ADR in M1 | — |
| Later | Redis, S3-compatible storage, Docker → Kubernetes, GitHub Actions, OpenTelemetry | — |

## Milestones

### M0 — Foundations
**Works:** monorepo skeleton; `docker compose up` runs the stack locally; every PR is checked by CI.
**Practices:** issue → branch → PR → merge, ADRs, conventional commits, CI checks, branch protection.

### P — Plain Java API (learning track)
**Works:** `apps/api-plain` answers the same waitlist contract as the future Spring API, with no framework: sockets, HTTP, threads, router, JSON, validation, JDBC, connection pool, wiring, graceful shutdown. Local only.
**Practices:** learn each mechanism by hand, then compare it with the Spring piece that replaces it. See ADR 0006.

### M1 — Walking skeleton
**Works:** a page that calls the API, which reads from the database — deployed live on a VPS with a domain and HTTPS, behind an **nginx** reverse proxy.
**Practices:** API-first with OpenAPI, environments (local → staging → production), deploying from day one.

### M2 — Auth
**Works:** sign up, log in/out, email verification, password reset, then sign in with Google/GitHub.
**Practices:** security basics (Dependabot, secret scanning, OWASP Top 10), testing pyramid with Testcontainers.

### M3 — Profiles
**Works:** username, avatar upload, bio, public profile page.
**Practices:** object storage, public vs private data.

### M4 — Notes
**Works:** create, edit, delete notes with a rich editor (TipTap), autosave, collections, tags.
**Practices:** design docs before big features; indexes and query plans; pagination; avoiding N+1 queries; optimistic UI.

### M5 — Saving links
**Works:** paste a URL and it is saved with title, image and description fetched in the background.
**Practices:** background jobs and queues (Redis), SSRF protection, feature flags.

### M6 — Search
**Works:** search across notes and saved links.
**Practices:** PostgreSQL full-text search, measuring query performance.

### M7 — Sharing & visibility
**Works:** private / shared with someone / public notes and collections.
**Practices:** authorization enforced in one place, permission tests.

### M8 — Production grade
**Works:** monitoring, logs, alerts, backups, automated deploys.
**Practices:** observability (OpenTelemetry, Grafana), performance budgets, SLOs, postmortems, restore drills.

### M9 — Kubernetes & cloud
**Works:** Fade runs on Kubernetes on a cloud provider.
**Practices:** infrastructure as code (Terraform), GitOps, autoscaling, JVM tuning in containers.

## After M9 — feats

Anchors, pass it on, playlists of moments, presence, the public feed, native embeds, watch parties, and the rest of [FEATURES.md](FEATURES.md). Later still: version control for notes, status tickets, RAG.

## Performance targets

Introduced as automated budgets in M8, but they guide every milestone:

- 95% of API requests answer in under **200 ms**
- Pages show their main content in under **2.5 s** (Largest Contentful Paint)
- User actions (save, edit) **feel instant** through optimistic UI
