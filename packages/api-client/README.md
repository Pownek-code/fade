# @fade/api-client

TypeScript types and a typed client for the Fade API, **generated from the API's OpenAPI contract** (`apps/api/openapi.json`). The web app talks to the API only through this package, so a frontend/backend mismatch is a compile error.

## When the API changes

```bash
cd apps/api && ./gradlew exportOpenApi    # 1. Java code → openapi.json
cd ../.. && npm run generate              # 2. openapi.json → packages/api-client/src/schema.ts
npm run typecheck                         # 3. every TypeScript use is checked against it
```

Commit `openapi.json` and `src/schema.ts` together with the API change.

## Use

```ts
import { createApiClient } from "@fade/api-client";

const api = createApiClient("http://localhost:8080");
const { data, error, response } = await api.POST("/api/waitlist", { body: { email: "a@b.com" } });
// data: { position: number } | undefined      (201 / 200)
// error: Problem | undefined                  (400)
```

`src/schema.ts` is generated: never edit it by hand.
