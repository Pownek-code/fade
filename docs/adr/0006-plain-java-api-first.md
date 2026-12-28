# 6. Build a plain Java API before the Spring API

Date: 2026-12-28

## Status

Accepted. Complements [0004](0004-backend-java-spring-boot.md): Spring Boot stays the backend that goes to production.

## Context

Fade is a learning project (see `CLAUDE.md`). ADR 0004 chose Spring Boot, and the first Spring work (Docker Compose, PostgreSQL with Flyway, the waitlist API, OpenAPI, the typed client, the landing page, configuration) was written as PRs #41–#47.

Reading that code showed a problem: Spring hides exactly the mechanisms this project wants to teach. `@GetMapping` hides the socket, the HTTP parser, the worker threads and the table of paths. `@RequestBody` hides the JSON parser. `@Valid` hides validation. Spring Data hides JDBC, SQL, transactions and the connection pool. The application context hides object creation and wiring. Using these annotations before knowing what they replace teaches the annotations, not the engineering.

## Options considered

### A. Keep Spring only
- ✅ No extra work; the fastest way to a deployed M1
- ❌ The mechanisms stay hidden; every annotation stays "magic"

### B. Replace Spring in `apps/api` with plain Java for the first version
- ✅ Everything is learned by hand, and the hand-written version is the real product
- ❌ A self-written HTTP server would face the internet without the hardening Tomcat has (slow clients, malformed requests, header limits…)
- ❌ The API would be written twice on the main path, and the twin builds with Oussama would stop

### C. A second program, `apps/api-plain`, next to the Spring API
- ✅ Every mechanism is written by hand first, then compared with the Spring piece that replaces it
- ✅ Both programs implement **the same contract** (paths, JSON, status codes, table), so the web app can use either one by changing `API_URL`, and each one checks the other
- ✅ The Spring API and the roadmap stay as they are
- ❌ The plain program never goes to production; it costs time that does not ship features

## Decision

Option C. We build `apps/api-plain` in ten stages (milestone **P — Plain Java API**, label `plain-java`), and only then rebuild the Spring API from a fresh start (the PRs #41–#47 were closed; issues #7 and #18–#23 stay open for it).

Rules for the plain version:

- **Allowed:** the JDK (Java 21), Gradle with the `application` plugin, the PostgreSQL JDBC driver (from stage 7). In tests only: JUnit 5 and Testcontainers.
- **Not allowed:** any framework or library that does a job we want to learn: no Spring, no servlet container, no Jackson/Gson, no Hibernate, no Flyway, no HikariCP, no dependency-injection library, no `com.sun.net.httpserver`.
- Port **8081** (the Spring API keeps 8080). Package `com.fade.plain`.
- Each stage ends with a comparison: which Spring piece replaces the code we wrote.

| Stage | Issue | What we write by hand | What it replaces in Spring |
|---|---|---|---|
| 1 | #49 | TCP server with `ServerSocket` | Tomcat connector |
| 2 | #50 | HTTP/1.1 parser and response writer | Tomcat HTTP processing, `HttpServletRequest` |
| 3 | #51 | Thread per connection, pools, virtual threads, timeouts | Tomcat worker pool, `spring.threads.virtual.enabled` |
| 4 | #52 | Router: (method, path) → handler, 404/405/500 | `DispatcherServlet`, `@GetMapping` |
| 5 | #53 | JSON writer and reader with reflection | Jackson, message converters, `@RequestBody` |
| 6 | #54 | Waitlist in memory, validation, Problem Details | `@Valid`, Bean Validation, `ResponseEntityExceptionHandler` |
| 7 | #55 | JDBC repository and a tiny migration runner | Spring Data JPA, Hibernate, Flyway |
| 8 | #56 | Connection pool | HikariCP |
| 9 | #57 | Configuration from the environment, wiring in `main` | `Environment`, `@ConfigurationProperties`, application context |
| 10 | #58 | Graceful shutdown, health check, request log | Spring Boot shutdown, Actuator |

## Consequences

- The Spring API on `main` stays the small skeleton (`/api/ping`, Actuator) until the plain track is done; M1 moves later.
- The plain API must not be exposed to the internet. It runs locally and in tests only.
- Docker Compose work (#7) can continue in parallel; the plain API gets its own Dockerfile in stage 10.
- When the Spring work restarts, each Spring feature is introduced by pointing at the plain class it replaces.
- The architecture of the plain server (layers, threads, errors, packages) is in [PLAIN-ARCHITECTURE.md](../PLAIN-ARCHITECTURE.md).
