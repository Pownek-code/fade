import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  // Don't generate AGENTS.md (instructions for AI coding tools) on `next dev`.
  agentRules: false,
};

export default nextConfig;
