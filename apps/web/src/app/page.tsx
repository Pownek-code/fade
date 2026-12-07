import { connection } from "next/server";

import { getWaitlistCount } from "@/lib/api";

import styles from "./page.module.css";
import { WaitlistForm } from "./waitlist-form";

// A Server Component (the default): it runs on the Next.js server for every request, calls
// the API there, and the browser receives finished HTML, count included. Only <WaitlistForm>
// ships JavaScript to the browser.
export default async function Home() {
  // Render on every request (not once at build time), so the count is always current.
  await connection();
  const count = await getWaitlistCount();

  return (
    <main className={styles.main}>
      <section className={styles.card}>
        <p className={styles.brand}>Fade</p>
        <h1 className={styles.title}>Save, point at and pass on knowledge from anywhere.</h1>
        <p className={styles.lead}>
          Keep the exact spot that matters in a video, an article or a file, add your notes, and
          pass it on to the people who need it.
        </p>

        {count === null ? (
          <p className={styles.unavailable} role="status">
            The waitlist is temporarily unavailable. Please come back in a moment.
          </p>
        ) : (
          <>
            <WaitlistForm />
            <p className={styles.count}>{describeCount(count)}</p>
          </>
        )}
      </section>
    </main>
  );
}

function describeCount(count: number): string {
  if (count === 0) return "Be the first to join.";
  if (count === 1) return "1 person is waiting";
  return `${new Intl.NumberFormat("en-US").format(count)} people are waiting`;
}
