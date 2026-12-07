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
├── layout.tsx         wraps every page (<html>, <body>, metadata, viewport), loads globals.css
├── globals.css        colour tokens (light/dark) and base styles — the only global CSS
├── page.tsx           the landing page "/" — a Server Component (fetches the count)
├── page.module.css    its styles (CSS Module: class names are scoped to this file)
├── waitlist-form.tsx  the form — a Client Component ("use client")
├── actions.ts         the `join` Server Action ("use server") the form calls
└── honeypot.ts        name of the hidden anti-bot field
src/lib/
└── api.ts             server-only access to the API through @fade/api-client
```

The browser never calls the API: the form calls a **Server Action**, which runs on the Next.js server and calls the API at `API_URL`.

The API is called **only** through `@fade/api-client` (`packages/api-client`), whose types are generated from the API's OpenAPI contract. See its README for how to regenerate them.

Each folder under `src/app/` becomes a URL: `src/app/notes/page.tsx` → `/notes`.
