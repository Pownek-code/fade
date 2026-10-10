# Learning roadmap

Fade is also a way to learn production software engineering end to end. The rule: **understand the concept before writing the code.** Each phase lists what we build and what you should be able to explain afterwards.

Check a box when you can explain it to someone else without notes.

Phases are grouped by topic; [ROADMAP.md](ROADMAP.md) says which milestone needs which. The backend is Java 21 + Spring Boot, so Phase 1 also covers Java itself, Spring's dependency injection and JPA.

## Phase 0 — Engineering foundations
Build: repo structure, branch + PR workflow, ADRs, CI that runs lint and tests.
- [ ] Git beyond basics: branches, rebase vs merge, conventional commits
- [ ] What CI is and why every PR runs it
- [ ] Monorepo vs multiple repos — trade-offs
- [ ] Writing an ADR: context, decision, consequences

## Phase 1 — Backend & database core
Build: API for accounts, profiles and notes; database schema and migrations; auth.
- [ ] Java 21 essentials: classes, records, interfaces, generics, exceptions, collections
- [ ] Gradle: tasks, dependencies, the wrapper
- [ ] Spring Boot: dependency injection, beans, what auto-configuration does
- [ ] JPA/Hibernate: entities, the persistence context, lazy loading, N+1 queries
- [ ] How HTTP works: methods, status codes, headers, idempotency
- [ ] REST API design (and when not to use REST)
- [ ] Relational modeling: tables, keys, normalization, JSON columns
- [ ] Indexes: what they are, how a B-tree lookup works, how to read a query plan
- [ ] Transactions and isolation levels
- [ ] Migrations: changing a schema without downtime
- [ ] Authentication vs authorization; sessions vs tokens; OAuth
- [ ] Testing pyramid: unit, integration, end-to-end

## Phase 2 — Containers
Build: run the whole stack locally with one command.
- [ ] What a container really is (namespaces, cgroups) vs a VM
- [ ] Images, layers, caching, multi-stage builds
- [ ] Docker Compose: services, networks, volumes
- [ ] Environment config and secrets (12-factor app)

## Phase 3 — Capture pipeline
Build: save → extract → snapshot → enrich, in background workers.
- [ ] Job queues and workers; retries, backoff, dead-letter queues
- [ ] Idempotency: why a job running twice must not break anything
- [ ] Object storage (S3-style) vs database storage
- [ ] Web scraping vs APIs; rate limits; legal/ToS limits
- [ ] Content hashing and ETags for change detection

## Phase 4 — Frontend & browser extension
Build: web app for anchors and notes; extension that captures from the page you're on.
- [ ] How the browser renders a page; the DOM
- [ ] Client state vs server state
- [ ] Text selection → robust anchors (quote + prefix/suffix, fuzzy matching)
- [ ] Browser extension architecture: content scripts, background worker, permissions
- [ ] Web security: CORS, CSRF, XSS, CSP

## Phase 5 — Real-time (presence, follow mode, watch parties, study rooms)
- [ ] TCP vs UDP; what latency and jitter are
- [ ] WebSockets vs polling vs Server-Sent Events
- [ ] Pub/sub and fan-out across multiple servers
- [ ] Clock sync and drift correction (watch parties)
- [ ] Ephemeral vs durable state

## Phase 6 — Feed & ranking (FYP, "this helped", temperature)
- [ ] Ranking formulas: Reddit hot, Wilson score, time decay
- [ ] Candidate generation + ranking (two-stage recommenders)
- [ ] Embeddings and similarity search
- [ ] Caching: what to cache, invalidation, TTLs
- [ ] Abuse and anti-gaming basics

## Phase 7 — Native embeds (Discord, Slack, …)
- [ ] Open Graph / oEmbed and how link unfurling bots work
- [ ] Server-side image rendering for cards
- [ ] Webhooks and bot APIs (Slack Block Kit, Discord interactions)
- [ ] CDNs and edge caching
- [ ] Permission checks on public preview endpoints

## Phase 8 — Production & cloud
- [ ] Reverse proxies (nginx): routing, TLS termination, forwarded headers, buffering
- [ ] TLS certificates and ACME (Let's Encrypt, certbot, renewal)
- [ ] Cloud fundamentals: regions, VPCs, managed services, IAM
- [ ] Infrastructure as code (Terraform or similar)
- [ ] Kubernetes: pods, deployments, services, ingress, config, autoscaling
- [ ] CI/CD: build, test, deploy, roll back
- [ ] Observability: logs, metrics, traces, alerts
- [ ] Reliability: backups, restore drills, SLOs, incident response
- [ ] Scaling: load balancing, read replicas, sharding, queues as buffers

## Phase 9 — Later feats
- [ ] Append-only / event-log design (anchors, events)
- [ ] Version control for documents (snapshots, diffs, CRDTs)
- [ ] RAG over anchors (chunking, hybrid search, citations)
