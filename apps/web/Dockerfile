# syntax=docker/dockerfile:1
#
# Build context = the REPO ROOT (see docker-compose.yml), because the web app is
# an npm workspace: it needs the root package.json + package-lock.json and the
# packages it depends on (packages/api-client). What gets sent is limited by
# apps/web/Dockerfile.dockerignore.

# ─────────────────────────────────────────────────────────────────────────────
# Stage 1 — deps: install node_modules for the whole workspace from the root
# lockfile. Only the package.json files are copied, so this layer is reused
# until a dependency changes, not when source code changes.
# ─────────────────────────────────────────────────────────────────────────────
FROM node:24-slim AS deps
WORKDIR /repo
COPY package.json package-lock.json ./
COPY apps/web/package.json apps/web/
COPY packages/api-client/package.json packages/api-client/
# `npm ci` installs exactly what the lockfile says. The cache mount keeps npm's
# download cache between builds.
RUN --mount=type=cache,target=/root/.npm npm ci

# ─────────────────────────────────────────────────────────────────────────────
# Stage 2 — build: compile the app with `next build`.
# ─────────────────────────────────────────────────────────────────────────────
FROM node:24-slim AS build
WORKDIR /repo
ENV NEXT_TELEMETRY_DISABLED=1
# node_modules (root, plus any nested per-workspace ones) from stage 1.
COPY --from=deps /repo ./
COPY packages packages
COPY apps/web apps/web
# With `output: "standalone"` (next.config.ts), Next.js traces which files the
# server really needs and copies them into apps/web/.next/standalone, with a
# minimal node_modules and an apps/web/server.js entry point.
RUN npm run build --workspace apps/web

# ─────────────────────────────────────────────────────────────────────────────
# Stage 3 — run: only the standalone server + static assets. No dev
# dependencies, no source code, no full node_modules.
# ─────────────────────────────────────────────────────────────────────────────
FROM node:24-slim
WORKDIR /app
ENV NODE_ENV=production \
    NEXT_TELEMETRY_DISABLED=1 \
    PORT=3000 \
    HOSTNAME=0.0.0.0
# HOSTNAME=0.0.0.0: listen on every interface of the container, otherwise the
# server only answers on the container's own localhost and Docker can't reach it.

# The node image already has a non-root user called `node` (UID 1000).
# The standalone folder mirrors the monorepo layout (apps/web/server.js).
COPY --from=build --chown=node:node /repo/apps/web/.next/standalone ./
COPY --from=build --chown=node:node /repo/apps/web/.next/static ./apps/web/.next/static
USER node

EXPOSE 3000
# Exec form: node is PID 1 and gets SIGTERM directly.
CMD ["node", "apps/web/server.js"]
