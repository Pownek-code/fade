import { connection } from "next/server";

import { Counter } from "./counter";

// A Server Component (the default): this function runs on the server,
// and the browser receives finished HTML.
export default async function Home() {
  // Opt out of build-time prerendering: render this page on every request.
  await connection();
  const renderedAt = new Date().toISOString();

  return (
    <main>
      <h1>Fade</h1>
      <p>Rendered on the server for this request at {renderedAt}</p>
      <Counter />
    </main>
  );
}
