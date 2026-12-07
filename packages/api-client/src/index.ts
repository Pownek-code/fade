// The only door from TypeScript to the Fade API.
//
// schema.ts is GENERATED from apps/api/openapi.json (npm run generate): never edit it by hand.
// It contains only types: `paths` (every URL, method, request and response) and
// `components` (the schemas: JoinRequest, PositionResponse, Problem…).
//
// openapi-fetch is a ~6 kB wrapper around fetch() that is typed by `paths`: the URL must be a
// real path of the API, the body must match its request schema, and `data` / `error` get the
// response types. A mismatch with the API is a compile error.
import createClient from "openapi-fetch";

import type { components, paths } from "./schema";

export type { components, paths };

type Schemas = components["schemas"];
export type JoinRequest = Schemas["JoinRequest"];
export type PositionResponse = Schemas["PositionResponse"];
export type CountResponse = Schemas["CountResponse"];
export type Problem = Schemas["Problem"];

/** A client for the API at `baseUrl` (e.g. http://api:8080 inside Compose). */
export function createApiClient(baseUrl: string) {
  return createClient<paths>({ baseUrl });
}

export type ApiClient = ReturnType<typeof createApiClient>;
