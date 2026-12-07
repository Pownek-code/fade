# api

Fade's backend: Java 21 + Spring Boot 4, built with Gradle ([ADR 0004](../../docs/adr/0004-backend-java-spring-boot.md)).

## Commands

Run from `apps/api/`:

| Command | What it does |
|---|---|
| `./gradlew test` | Compile and run all tests (needs Docker running: Testcontainers starts a real PostgreSQL) |
| `./gradlew bootRun` | Start the API on http://localhost:8080. Needs `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` (see the root `.env.example`); with `docker compose up db` running: `DB_URL=jdbc:postgresql://localhost:5432/fade DB_USERNAME=fade DB_PASSWORD=<your .env password> SPRING_PROFILES_ACTIVE=local ./gradlew bootRun` |
| `./gradlew build` | Tests + build a runnable jar in `build/libs/` |
| `./gradlew exportOpenApi` | Regenerate the API contract `openapi.json` after changing an endpoint or a request/response record; commit it |

Usually it's simpler to run everything with `docker compose up --build` from the repo root.

## API contract (OpenAPI)

- `openapi.json` is the **contract** of this API, generated from the code by springdoc. It's committed, so every API change shows up in the PR diff.
- `./gradlew test` fails if `openapi.json` doesn't match the code: run `./gradlew exportOpenApi` and commit the result.
- Interactive docs: http://localhost:8080/swagger-ui.html, only with the `local` profile (on in `docker compose`).

## Database

- Schema changes are **Flyway migrations** in `src/main/resources/db/migration`, named `V<number>__<what_it_does>.sql`. Flyway applies the new ones at startup and records them in `flyway_schema_history`.
- **Never edit a migration that is merged**: add a new one. Flyway checks each applied file's checksum and refuses to start if it changed.
- Hibernate runs with `ddl-auto: validate`: it checks the tables match the entities but never changes them.
- Look inside: `docker compose exec db psql -U fade fade`, then `\dt`.

Always use `./gradlew` (the wrapper), not a globally installed `gradle`: the wrapper pins the exact Gradle version in `gradle/wrapper/gradle-wrapper.properties`, so every machine and CI builds the same way.

## Endpoints

| Endpoint | Purpose |
|---|---|
| `POST /api/waitlist` | Join the waitlist: `{"email":"a@b.com"}` → `201 {"position":42}` (new), `200` (already there), `400` Problem Details (invalid) |
| `GET /api/waitlist/count` | `{"count":42}` |
| `GET /api/ping` | Example endpoint: `{"message":"pong","time":"..."}` |
| `GET /actuator/health` | Health check (`UP` / `DOWN`), used by Docker, load balancers and Kubernetes |
| `GET /actuator/health/liveness`, `/readiness` | Kubernetes probes (M9) |

## Layout

```
src/main/java/com/fade/api/
├── FadeApiApplication.java   entry point
├── ApiExceptionHandler.java  errors → Problem Details (RFC 9457) for every controller
├── ping/                     one package per feature ("package by feature")
└── waitlist/                 Controller (HTTP) → Service (rules) → Repository (SQL) → Entry (table)
src/main/resources/
├── application.yml           configuration shared by every environment (values come from env vars)
├── application-local.yml     profile `local`: Swagger UI + SQL logging
├── application-prod.yml      profile `prod`: no API docs, no SQL logging
└── db/migration/             Flyway SQL migrations (V1__…, V2__…)
src/test/java/...             tests mirror the main tree
```
