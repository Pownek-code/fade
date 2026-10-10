# 3. Use Next.js with TypeScript for the frontend

Date: 2026-10-09

## Status

Accepted

## Context

The web app must feel fast and smooth. Fade will also have **public pages** (profiles, public notes, later the public feed and anchor pages) that must load fast for first-time visitors, be indexable by search engines and be readable by link-preview bots (Discord, Slack) for native embeds. The frontend talks to a separate backend API ([ADR 0004](0004-backend-java-spring-boot.md)).

## Options considered

### A. Next.js (React) + TypeScript
- ✅ Server-side rendering: public pages arrive as ready HTML, fast and readable by bots and search engines
- ✅ Industry standard, large ecosystem, React skills transfer everywhere
- ✅ TypeScript catches errors at compile time and makes the API contract explicit
- ❌ More concepts than a plain SPA (server vs client components, caching rules)

### B. React + Vite (single-page app)
- ✅ Simpler mental model, very fast dev server
- ❌ Pages render in the browser only: slower first load, weak for SEO and link previews

### C. Other frameworks (SvelteKit, Nuxt/Vue)
- ✅ Excellent and often lighter
- ❌ Smaller job market than React; fewer resources

## Decision

Next.js with TypeScript. Next.js is used **as a frontend only**; business logic and data live in the Java API. TypeScript types for API calls are generated from the OpenAPI contract (M1).

## Consequences

- Public pages can be server-rendered for speed, SEO and embeds.
- We must learn the server/client component split and Next.js caching.
- Two runtimes in production (Node for web, JVM for API), each with its own container.
