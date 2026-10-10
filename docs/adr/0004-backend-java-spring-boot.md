# 4. Use Java 21 and Spring Boot for the backend

Date: 2026-10-09

## Status

Accepted

## Context

The backend holds accounts, auth, notes, permissions and background jobs. Two goals drive the choice:

1. Learn the **workflow, tools and architecture used in large companies**.
2. Keep the app **fast**. Most user-felt latency comes from the database, network and frontend; backend language speed matters less than how it is used.

## Options considered

### A. Java 21 + Spring Boot
- ✅ Dominant in large companies (banks, enterprise, big tech) and in the local job market
- ✅ Spring Security, Spring Data/JPA, Actuator: mature, battle-tested building blocks for exactly this kind of app
- ✅ Teaches enterprise architecture: dependency injection, layered design, transactions
- ✅ Fast at steady state (JIT); modern Java has records and virtual threads
- ❌ Lots of "magic" (annotations) that can hide what happens — mitigated by explaining each mechanism before using it
- ❌ Higher memory use and slower startup than Go; matters for cost and deploys, not for users

### B. Go
- ✅ Simple, explicit, tiny binaries, native to the cloud/Kubernetes ecosystem
- ❌ Less common in large enterprise backends; fewer batteries included for auth and data access

### C. TypeScript (Node, Fastify/NestJS)
- ✅ One language with the frontend
- ❌ Teaches less about typed enterprise backends and concurrency

## Decision

Java 21 (LTS) with Spring Boot, built with **Gradle** (wrapper committed). Layered structure: controller → service → repository. The API contract is described with OpenAPI.

## Consequences

- Every Spring feature is introduced with an explanation of what it does underneath.
- Watch for JPA pitfalls (N+1 queries, lazy loading) from M4 on.
- Integration tests run against a real PostgreSQL with Testcontainers.
- JVM memory and startup tuning becomes part of the Kubernetes milestone.
- Another language (e.g. Go, or Python for AI workers) can still be used for specific apps in the monorepo later.
