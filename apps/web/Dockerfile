# syntax=docker/dockerfile:1

# ─────────────────────────────────────────────────────────────────────────────
# Stage 1 — deps: install node_modules from the lockfile only.
# Re-runs only when package.json or package-lock.json change.
# ─────────────────────────────────────────────────────────────────────────────
FROM node:24-slim AS deps
WORKDIR /app
COPY package.json package-lock.json ./
# `npm ci` installs exactly what the lockfile says (unlike `npm install`, which
# may update it). The cache mount keeps npm's download cache between builds.
RUN --mount=type=cache,target=/root/.npm npm ci

# ─────────────────────────────────────────────────────────────────────────────
# Stage 2 — build: compile the app with `next build`.
# ─────────────────────────────────────────────────────────────────────────────
FROM node:24-slim AS build
WORKDIR /app
ENV NEXT_TELEMETRY_DISABLED=1
COPY --from=deps /app/node_modules ./node_modules
COPY . .
# With `output: "standalone"` (next.config.ts), Next.js traces which files the
# server really needs and copies them into .next/standalone, with a minimal
# node_modules and a server.js entry point.
RUN npm run build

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
COPY --from=build --chown=node:node /app/.next/standalone ./
COPY --from=build --chown=node:node /app/.next/static ./.next/static
USER node

EXPOSE 3000
# Exec form: node is PID 1 and gets SIGTERM directly.
CMD ["node", "server.js"]
