# 5. Use PostgreSQL as the main database

Date: 2026-10-09

## Status

Accepted

## Context

Fade's data is relational: users own notes, notes belong to collections, collections are shared with users, events point to items. We will also need full-text search (M6), flexible structured content (rich-text notes as JSON) and, later, vector search for RAG.

## Options considered

### A. PostgreSQL
- ✅ Relational with strong consistency and transactions
- ✅ `jsonb` for structured content, built-in full-text search, `pgvector` for embeddings later
- ✅ Free, open source, offered as a managed service by every cloud
- ❌ Scaling writes beyond one machine needs planning (read replicas, partitioning) — far beyond our current needs

### B. MySQL / MariaDB
- ✅ Also relational and widely used
- ❌ Weaker JSON, search and extension ecosystem for our needs

### C. MongoDB
- ✅ Flexible documents
- ❌ Our data is highly relational (ownership, sharing, permissions); joins and constraints would end up in application code

## Decision

PostgreSQL. Schema changes go through versioned **Flyway** migrations committed with the code; nobody edits the database by hand.

## Consequences

- One database covers relational data, JSON content, search and later vectors, keeping operations simple.
- Migrations are reviewed in PRs like any other code.
- Indexing and query plans become core skills (M4, M6).
