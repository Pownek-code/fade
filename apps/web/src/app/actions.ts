"use server";
// "use server" marks every export of this file as a Server Action: a function that runs on
// the Next.js server, but that a client component can call (Next.js turns the call into a
// POST request to this page and sends back the result). The browser never sees the code
// below, API_URL, or the API itself.

import { revalidatePath } from "next/cache";

import { joinWaitlist } from "@/lib/api";

import { HONEYPOT_FIELD } from "./honeypot";

export type JoinState =
  | { status: "idle" }
  | { status: "success"; position: number | null }
  | { status: "error"; message: string };

/**
 * Called by the form through useActionState: receives the previous state and the submitted
 * FormData, returns the new state that the form renders.
 */
export async function join(_previous: JoinState, formData: FormData): Promise<JoinState> {
  if (String(formData.get(HONEYPOT_FIELD) ?? "") !== "") {
    // A bot: pretend it worked (so it doesn't retry differently) but call nothing.
    return { status: "success", position: null };
  }

  const email = String(formData.get("email") ?? "");
  const outcome = await joinWaitlist(email);

  if (outcome.ok) {
    // Re-render "/" so the count on the page includes this new person.
    revalidatePath("/");
    return { status: "success", position: outcome.position };
  }
  if (outcome.reason === "invalid") {
    return { status: "error", message: "Please enter a valid email address." };
  }
  return {
    status: "error",
    message: "The waitlist is temporarily unavailable. Please try again in a moment.",
  };
}
