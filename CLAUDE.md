# Fade — instructions for Claude

## This is a learning project

The owner is a software engineer using Fade to learn production engineering end to end (databases, backend, networking, Docker, Kubernetes, cloud, frontend, security). Never build blindly:

- Before implementing something, explain the concept behind it and why we're doing it this way, like teaching in person. Use concrete examples and plain language.
- Point out the trade-offs and the alternatives we're not choosing.
- After a piece of work, explain what was done and what to take away from it.
- Reference the matching section of `docs/LEARNING.md` when a concept comes up.

## Stack

Next.js + TypeScript (`apps/web`), Java 21 + Spring Boot with Gradle (`apps/api`), PostgreSQL with Flyway. Milestones in `docs/ROADMAP.md`. Spring is full of annotations that hide mechanisms: explain what each one does underneath before relying on it.

## Workflow

- One GitHub issue per branch: `feat/N-...`, `fix/N-...`, `chore/N-...`, `docs/N-...`, `perf/N-...`; PR body says `Closes #N`.
- Significant technical decisions get an ADR in `docs/adr/` (see ADR 0001).
- Commits and PRs are under the owner's name only: no Claude co-author trailer, no "Generated with Claude Code" line.

## Key docs

- `docs/VISION.md`, `docs/ROADMAP.md`, `docs/FEATURES.md` (feats, with brainstorm IDs), `docs/ARCHITECTURE.md`, `docs/LEARNING.md`
