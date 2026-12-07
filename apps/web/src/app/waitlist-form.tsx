"use client";
// A Client Component: it needs the browser for typing, the pending state and showing the
// result without a page reload. Its only link to the server is the `join` Server Action.

import { useActionState } from "react";

import { join, type JoinState } from "./actions";
import { HONEYPOT_FIELD } from "./honeypot";
import styles from "./page.module.css";

const initialState: JoinState = { status: "idle" };

export function WaitlistForm() {
  // useActionState wires the form to the Server Action:
  // - `formAction` goes in <form action>; submitting calls join(state, formData) on the server
  // - `state` is what join() returned last time
  // - `pending` is true while the request is in flight
  // It even works before JavaScript loads: the form then does a normal POST.
  const [state, formAction, pending] = useActionState(join, initialState);

  return (
    <form action={formAction} className={styles.form} noValidate>
      <div className={styles.row}>
        <label htmlFor="email" className={styles.visuallyHidden}>
          Email address
        </label>
        <input
          id="email"
          name="email"
          type="email"
          required
          autoComplete="email"
          placeholder="you@email.com"
          className={styles.input}
          aria-describedby="waitlist-status"
          aria-invalid={state.status === "error" ? true : undefined}
          disabled={pending}
        />
        <button type="submit" className={styles.button} disabled={pending}>
          {pending ? "Joining…" : "Join waitlist"}
        </button>
      </div>

      {/* Honeypot: off-screen, skipped by keyboard and screen readers, ignored by autofill. */}
      <div className={styles.honeypot} aria-hidden="true">
        <label htmlFor={HONEYPOT_FIELD}>Leave this empty</label>
        <input
          id={HONEYPOT_FIELD}
          name={HONEYPOT_FIELD}
          type="text"
          tabIndex={-1}
          autoComplete="off"
        />
      </div>

      {/* aria-live: screen readers announce the message when it appears. */}
      <p id="waitlist-status" className={styles.status} aria-live="polite">
        {state.status === "success" &&
          (state.position === null ? (
            <span className={styles.success}>✓ You&apos;re on the list!</span>
          ) : (
            <span className={styles.success}>✓ You&apos;re #{state.position} on the list!</span>
          ))}
        {state.status === "error" && <span className={styles.error}>{state.message}</span>}
      </p>
    </form>
  );
}
