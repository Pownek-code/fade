import path from "node:path";

import type { NextConfig } from "next";

// The monorepo root (two levels up from apps/web). Next.js needs it to find
// packages that live outside apps/web, like packages/api-client.
const monorepoRoot = path.join(__dirname, "../..");

const nextConfig: NextConfig = {
  // Don't generate AGENTS.md (instructions for AI coding tools) on `next dev`.
  agentRules: false,
  // Build a self-contained server in .next/standalone (only the files it
  // needs), so the Docker image doesn't carry the full node_modules.
  output: "standalone",
  // @fade/api-client ships TypeScript source (no build step), so Next.js
  // compiles it like our own code.
  transpilePackages: ["@fade/api-client"],
  // Trace and bundle files from the whole monorepo, not only apps/web.
  outputFileTracingRoot: monorepoRoot,
  turbopack: { root: monorepoRoot },
};

export default nextConfig;
