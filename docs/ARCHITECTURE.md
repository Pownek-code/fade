# Architecture — core ideas

Technology choices live in ADRs ([adr/](adr/)); the stack is summarised in [ROADMAP.md](ROADMAP.md). This file describes the concepts the **feats** are built around. The foundation (accounts, profiles, notes, saving, search, sharing — milestones M0–M9) comes first; anchors and events arrive after it.

## Two primitives

```
   ANCHORS                         EVENTS
   "an exact spot in anything"     "who did what to which anchor, when"
        │                                │
        ├─ playlists, pass it on,        ├─ feed / FYP, temperature,
        │  embeds                        │  "this helped", travel map
        └─ notes, layers, reactions,     └─ handoff pack, cohort layer,
           confusion map                    shadow expert, dibs

   LIVE LAYER (ephemeral, not stored): presence, follow mode,
   watch-party sync, study rooms. Anything worth keeping becomes an event.
```

### Anchors

Modeled on the [W3C Web Annotation Data Model](https://www.w3.org/TR/annotation-model/). An anchor stores **several selectors** so it survives changes to the source:

| Content | Primary selector | Fallback |
|---|---|---|
| Web page | quoted text + prefix/suffix | text position, CSS path |
| Video / audio | time range | transcript text of the range |
| PDF | page + rectangle | quoted text |
| Code (GitHub) | file + lines at a commit SHA | the code text |
| Thread (Reddit…) | comment ID | author + text |

Every capture stores a **snapshot** (extracted text / transcript). If re-anchoring fails, the anchor becomes *orphaned* and falls back to the snapshot — never silently wrong.

### Events

An append-only log. Nothing is overwritten. Features are queries over the log (temperature = time-decayed event count, confusion map = ❓ grouped by position, travel map = graph of "passed" events, etc.).

## Cross-cutting rules

- **Visibility** (`private | team | public`) on every anchor, note and event, enforced in one place and applied to feeds, search, embeds and AI answers.
- **Capture is a pipeline**: save → extract → snapshot → enrich → apply intent rules, run in background jobs.
- **Embeds** are served per platform: Open Graph meta for crawlers (quote cards, timestamped video), native apps (Slack/Discord) for interactive actions. Private anchors never leak through previews.

## Spikes for when the feats start

1. **Anchor spike** — anchors on an article, a YouTube video and a GitHub file; edit the article and prove re-anchoring works.
2. **Embed spike** — paste an anchor link in Discord, get a quote card and a YouTube preview that plays from the timestamp.
