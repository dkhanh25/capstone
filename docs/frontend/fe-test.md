---
type: "Playbook"
title: "capstone-fe-test"
description: "Verify Eterate frontend behavior with Vitest, Testing Library, MSW, Playwright, axe and the mock dashboard."
tags: ["team-workflow"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-12-24T16:15:00Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id":"FRONTEND","resource":"/frontend/README.md","title":"Frontend setup"}]
---

# capstone-fe-test

Read the FR and NFR acceptance conditions for the changed flow. Map each scenario to a measurable assertion. Use isolated QueryClient instances and reset mock data between cases. Reuse the same handlers in Vitest, Storybook and the localhost server. Seed from synthetic fixtures. Ensure unknown requests fail visibly. Never depend on real credentials.

Test rendered behavior by role and accessible name. Exercise latency, retries, mutation replay, stale writes, session cleanup and job outcomes where relevant. Run `pnpm test:run`, `pnpm build` and `pnpm test:e2e`. Browser tests use dedicated ports. Inspect sanitized request history and keyboard focus. Record browser versions, gaps and test outcomes. Do not claim production load or user-study acceptance from mocks.

[Frontend guide](index.md)
