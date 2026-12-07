import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  // Don't generate AGENTS.md (instructions for AI coding tools) on `next dev`.
  agentRules: false,
  // Build a self-contained server in .next/standalone (only the files it
  // needs), so the Docker image doesn't carry the full node_modules.
  output: "standalone",
};

export default nextConfig;
