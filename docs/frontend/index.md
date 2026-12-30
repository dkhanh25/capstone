---
type: "Playbook"
title: "capstone-frontend"
description: "Plan or maintain the Eterate React SPA foundation, dependencies, developer tooling, and shared conventions."
tags: ["team-workflow"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-12-24T16:15:00Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id":"FRONTEND","resource":"/frontend/README.md","title":"Frontend setup"}]
---

# capstone-frontend

Start at [frontend setup](../../frontend/README.md). Read D32, D33 and the applicable decisions through [the decision index](../decisions/index.md). Identify which feature, shared layer, or build boundary owns the change. Respect in-progress contract work and the frozen report.

Use pinned pnpm and Node from the manifest. Verify current stable versions, peer ranges, lockfile and generated outputs for dependency changes. Preserve one React instance. Keep browser configuration public and validated in T3 Env. Serve the static client with an HTML fallback to `_shell.html` after API and asset routes.

Use the narrowest playbook below. Run `pnpm check` and `pnpm build` for shared infrastructure changes. Verify Storybook and both browser profiles when affected. Report exact failures and which checks remain unmeasured.

## Interaction design

- [Workspace enhancements](enhancements.md) — Browser icon, persistent navigation, weekly reviews, search and empty goals.

- [UC00 account access](uc00-access.md) — Direct entry, session expiry, email links and return from reminders on mobile and desktop.
- [First visit and mobile navigation](navigation.md) — Public walkthrough, workspace shortcuts and goal selection.

## Task playbooks

- [capstone-fe-feature](fe-feature.md) — Build or revise an Eterate route, feature page, client state or user flow with TanStack Router, Query and Zustand.
- [capstone-fe-api](fe-api.md) — Connect an Eterate feature to OpenAPI, Orval hooks, Axios, Query invalidation and shared stateful MSW handlers.
- [capstone-fe-ui](fe-ui.md) — Translate Eterate Figma frames into accessible shadcn and Tailwind components, responsive layouts and Storybook stories.
- [capstone-fe-form](fe-form.md) — Implement Eterate typed forms, validation, error handling and draft retention with TanStack Form and Zod.
- [capstone-fe-test](fe-test.md) — Verify Eterate frontend behavior with Vitest, Testing Library, MSW, Playwright, axe and the mock dashboard.
