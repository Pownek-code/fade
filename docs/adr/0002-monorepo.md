# 2. Use a monorepo

Date: 2026-10-09

## Status

Accepted

## Context

Fade is not one program but several that work together:

- **Extension** — runs in the browser, captures anchors
- **Web app** — the site people use
- **API** — saves anchors and events, enforces permissions
- **Workers** — background jobs (extraction, transcripts, snapshots, re-checks)
- **Embed server** — renders anchors as native cards in Discord, Slack, etc.
- **Bots** — the Discord and Slack apps

Most of these share the same core code: the **anchor format** and the logic to re-find an anchor when a source changes (see [ARCHITECTURE.md](../ARCHITECTURE.md)). The extension creates anchors, the API stores them, the web app displays them and the embed server renders them. A change to that format touches four pieces at once.

The team is one developer for now, and the project is also a learning vehicle where seeing the whole system matters.

## Options considered

### A. Polyrepo — one repository per piece

- ✅ Each repository is small; CI per repo is fast
- ✅ Access can be granted per piece
- ✅ Each piece can be released completely independently
- ❌ Shared code (anchors) must be published as a versioned package and upgraded in every consumer: one change becomes 4–5 PRs
- ❌ Pieces drift onto different versions of the shared code and disagree in production
- ❌ No single place to see or test the whole system

### B. Monorepo — one repository, one folder per piece

```
fade/
├── apps/        web, api, extension, workers, embeds, bots
├── packages/    shared code (anchors first)
└── docs/
```

- ✅ **Atomic changes**: one PR updates shared code and every piece that uses it
- ✅ CI tests all affected pieces together, so breakage is caught before merge
- ✅ No internal package publishing; pieces import each other through a workspace tool
- ✅ The whole system is visible in one place
- ❌ CI slows down as the repo grows unless it only builds and tests what changed
- ❌ Access control is all-or-nothing
- ❌ Requires workspace tooling to wire the pieces together

## Decision

Use a **monorepo** with the layout above: deployable programs in `apps/`, shared libraries in `packages/`, documentation in `docs/`.

The workspace tool is not chosen here; it depends on the language(s) we pick, which gets its own ADR.

## Consequences

- Changing the anchor format is one PR, tested against every consumer.
- Every app still gets its own build and deploy, so they can scale and ship separately even though they live together.
- As the repo grows we will need CI that runs only on changed apps/packages (affected-only builds), and possibly a build cache. That is a known future task, not a blocker.
- If a piece ever needs strict separation (e.g. an external team, or open-sourcing one part), it can be extracted into its own repository later.
