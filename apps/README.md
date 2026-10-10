# apps/

Each folder here is a **deployable program**: something that gets built into its own container image and runs on its own.

| Folder | What it is | Status |
|---|---|---|
| `api/` | Backend — Java 21 + Spring Boot ([ADR 0004](../docs/adr/0004-backend-java-spring-boot.md)) | M0 |
| `web/` | Frontend — Next.js + TypeScript ([ADR 0003](../docs/adr/0003-frontend-nextjs.md)) | M0 |
| `workers/` | Background jobs (fetching links, snapshots…) | M5 |
| `extension/` | Browser extension | later |
| `embeds/` | Native cards for Discord, Slack… | feats |

Rule: an app may depend on code in `packages/`, but **never on another app**. Apps talk to each other over the network (HTTP, queues), not by importing each other's code.
