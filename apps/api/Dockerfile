# syntax=docker/dockerfile:1
# ↑ Parser directive (must be line 1): use the current Dockerfile syntax,
#   which we need for `RUN --mount=type=cache` below.

# ─────────────────────────────────────────────────────────────────────────────
# Stage 1 — build: a full JDK (it has javac), so Gradle can compile the code.
# Nothing from this stage ends up in the final image except the jar we copy.
# ─────────────────────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# Layer order = cache strategy. Steps that change rarely go first, so a code
# change only re-runs the steps after `COPY src`.

# 1. The Gradle wrapper. `--version` downloads the exact Gradle distribution
#    pinned in gradle/wrapper/gradle-wrapper.properties. This layer is reused
#    until we change the Gradle version.
COPY gradlew ./
COPY gradle gradle
RUN ./gradlew --version --no-daemon

# 2. The build scripts (dependencies, plugins). Changing a dependency
#    invalidates the cache from here on.
COPY settings.gradle.kts build.gradle.kts ./

# 3. The source code: changes on almost every commit, so it comes last.
COPY src src

# Build the fat jar (build/libs/app.jar, name set in build.gradle.kts).
# --mount=type=cache keeps downloaded libraries in a BuildKit cache between
#   builds, so they are not downloaded again (and are not stored in a layer).
# --no-daemon: one-shot build; a background daemon is useless in a container.
# -x test: tests run in `./gradlew test` on our machines, not in the image build.
RUN --mount=type=cache,target=/root/.gradle/caches \
    ./gradlew bootJar --no-daemon -x test

# ─────────────────────────────────────────────────────────────────────────────
# Stage 2 — run: only a JRE (no compiler, no Gradle, no source code).
# This is the image we ship.
# ─────────────────────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre
WORKDIR /app

# A system user without a home or login shell. UID fixed so file ownership is
# predictable on any host.
RUN useradd --system --uid 1001 fade

COPY --from=build /workspace/build/libs/app.jar app.jar

# From here on, and when the container starts, the process runs as fade (1001),
# not root. The API needs no root power: 8080 is above 1024.
USER fade

# Documentation only: the port the API listens on (publishing happens in Compose).
EXPOSE 8080

# Exec form (JSON array): java is PID 1 and receives SIGTERM from `docker stop`,
# so Spring shuts down cleanly. The shell form would make /bin/sh PID 1 instead.
ENTRYPOINT ["java", "-jar", "app.jar"]
