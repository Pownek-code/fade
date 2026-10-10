# web

Fade's frontend: Next.js 16 + React 19 + TypeScript ([ADR 0003](../../docs/adr/0003-frontend-nextjs.md)).

## Commands

Run from `apps/web/` (Node 24, see `.nvmrc`):

| Command                           | What it does                                                   |
| --------------------------------- | -------------------------------------------------------------- |
| `npm install`                     | Install the exact dependency versions from `package-lock.json` |
| `npm run dev`                     | Dev server on http://localhost:3000 with hot reload            |
| `npm run build`                   | Production build into `.next/`                                 |
| `npm start`                       | Serve the production build                                     |
| `npm run lint`                    | ESLint: catches bugs and bad patterns                          |
| `npm run typecheck`               | TypeScript: catches type errors                                |
| `npm run format` / `format:check` | Prettier: rewrite / verify formatting                          |

## Layout

```
src/app/
├── layout.tsx   wraps every page (<html>, <body>, metadata)
├── page.tsx     the "/" page — a Server Component
└── counter.tsx  a Client Component ("use client") — runs in the browser
```

Each folder under `src/app/` becomes a URL: `src/app/notes/page.tsx` → `/notes`.
