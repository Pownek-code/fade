# api

Fade's backend: Java 21 + Spring Boot 4, built with Gradle ([ADR 0004](../../docs/adr/0004-backend-java-spring-boot.md)).

## Commands

Run from `apps/api/`:

| Command | What it does |
|---|---|
| `./gradlew test` | Compile and run all tests |
| `./gradlew bootRun` | Start the API on http://localhost:8080 |
| `./gradlew build` | Tests + build a runnable jar in `build/libs/` |

Always use `./gradlew` (the wrapper), not a globally installed `gradle`: the wrapper pins the exact Gradle version in `gradle/wrapper/gradle-wrapper.properties`, so every machine and CI builds the same way.

## Endpoints

| Endpoint | Purpose |
|---|---|
| `GET /api/ping` | Example endpoint: `{"message":"pong","time":"..."}` |
| `GET /actuator/health` | Health check (`UP` / `DOWN`), used by Docker, load balancers and Kubernetes |
| `GET /actuator/health/liveness`, `/readiness` | Kubernetes probes (M9) |

## Layout

```
src/main/java/com/fade/api/
├── FadeApiApplication.java   entry point
└── ping/                     one package per feature ("package by feature")
src/main/resources/
└── application.yml           configuration
src/test/java/...             tests mirror the main tree
```
