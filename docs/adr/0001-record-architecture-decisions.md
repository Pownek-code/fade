# 1. Record architecture decisions

Date: 2026-10-09

## Status

Accepted

## Context

Fade will grow over a long time and is also a learning project. Decisions (database, language, hosting, …) will be forgotten or questioned later unless the reasoning is written down at the moment they are made.

## Decision

Every significant technical decision gets an Architecture Decision Record in `docs/adr/`, numbered in order, using this format:

- **Context** — the problem and the forces at play
- **Options considered** — with pros and cons
- **Decision** — what we chose
- **Consequences** — what becomes easier, what becomes harder

An ADR is never edited after it is accepted; if we change our mind, a new ADR supersedes it.

## Consequences

- Future contributors (and future us) can see *why*, not just *what*.
- Writing the options down forces us to actually compare them.
- Slight overhead per decision, which is acceptable.
