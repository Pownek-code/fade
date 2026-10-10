"use client";

import { useState } from "react";

// A Client Component: "use client" ships this code to the browser,
// so it can react to clicks.
export function Counter() {
  const [count, setCount] = useState(0);

  return (
    <button type="button" onClick={() => setCount(count + 1)}>
      Clicked {count} times
    </button>
  );
}
