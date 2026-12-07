# web

Fade's frontend: Next.js 16 + React 19 + TypeScript ([ADR 0003](../../docs/adr/0003-frontend-nextjs.md)).

## Commands

This app is an **npm workspace**: dependencies are installed once, from the **repo root**, into the root `node_modules` with the root `package-lock.json`.

```bash
# from the repo root
npm install
```

Then run from `apps/web/` (Node 24, see `.nvmrc`):

| Command                           | What it does                                                                                          |
| --------------------------------- | ----------------------------------------------------------------------------------------------------- |
| `npm run dev`                     | Dev server on http://localhost:3000 with hot reload (API at `API_URL`, default http://localhost:8080) |
| `npm run build`                   | Production build into `.next/`                                                                        |
| `npm start`                       | Serve the production build                                                                            |
| `npm run lint`                    | ESLint: catches bugs and bad patterns                                                                 |
| `npm run typecheck`               | TypeScript: catches type errors                                                                       |
| `npm run format` / `format:check` | Prettier: rewrite / verify formatting                                                                 |

## Layout

```
src/app/
├── layout.tsx   wraps every page (<html>, <body>, metadata)
├── page.tsx     the "/" page — a Server Component
└── counter.tsx  a Client Component ("use client") — runs in the browser
src/lib/
└── api.ts       server-only access to the API through @fade/api-client
```

The API is called **only** through `@fade/api-client` (`packages/api-client`), whose types are generated from the API's OpenAPI contract. See its README for how to regenerate them.

Each folder under `src/app/` becomes a URL: `src/app/notes/page.tsx` → `/notes`.
