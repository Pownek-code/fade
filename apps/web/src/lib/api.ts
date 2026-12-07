// Server-side access to the Fade API, built on the generated client.
//
// `import "server-only"` makes the build FAIL if a client component ever imports this file:
// API_URL (an internal address like http://api:8080) must never reach the browser.
import "server-only";

import { createApiClient } from "@fade/api-client";

export const api = createApiClient(process.env.API_URL ?? "http://localhost:8080");

// Never let a slow or hung API hang the page: give up after this long.
const TIMEOUT_MS = 3000;

/** How many people are waiting, or null if the API can't be reached. */
export async function getWaitlistCount(): Promise<number | null> {
  try {
    const { data } = await api.GET("/api/waitlist/count", {
      cache: "no-store",
      signal: AbortSignal.timeout(TIMEOUT_MS),
    });
    return data?.count ?? null;
  } catch {
    // Network error (API down, DNS, timeout…): the caller shows a fallback instead of crashing.
    return null;
  }
}

export type JoinOutcome =
  | { ok: true; position: number }
  | { ok: false; reason: "invalid"; message: string }
  | { ok: false; reason: "unavailable" };

/** Adds the email to the waitlist. Never throws: every failure is a typed outcome. */
export async function joinWaitlist(email: string): Promise<JoinOutcome> {
  try {
    const { data, error, response } = await api.POST("/api/waitlist", {
      body: { email },
      signal: AbortSignal.timeout(TIMEOUT_MS),
    });
    if (data) {
      // `data` is typed as PositionResponse: if the API renamed `position`,
      // this line would stop compiling after `npm run generate`.
      return { ok: true, position: data.position };
    }
    if (response.status === 400 && error) {
      // `error` is typed as Problem (the 400 response in openapi.json).
      return {
        ok: false,
        reason: "invalid",
        message: error.errors?.[0]?.message ?? error.detail ?? "Invalid email",
      };
    }
    // Any other status (500, 502…): the API is there but not working.
    return { ok: false, reason: "unavailable" };
  } catch {
    return { ok: false, reason: "unavailable" };
  }
}
