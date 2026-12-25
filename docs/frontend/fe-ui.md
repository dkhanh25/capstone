---
type: "Playbook"
title: "capstone-fe-ui"
description: "Translate Eterate Figma frames into accessible shadcn and Tailwind components, responsive layouts and Storybook stories."
tags: ["team-workflow"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-12-24T16:15:00Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id":"FRONTEND","resource":"/frontend/README.md","title":"Frontend setup"}]
---

# capstone-fe-ui

Read [RP12](../../report/research/rp12-ui-ux.md), relevant decisions and [NFR05](../requirements/quality/nfr05.md). Inspect matching desktop and mobile frames and verify any differences with current contract fields. Reuse tokens in app.css. Keep shadcn primitives in components/ui. Compose shared components for repeating interactions and keep domain widgets local.

Use Vietnamese labels, visible keyboard focus, textual state descriptions, accessible controls and preserved input. Offer no false affordance for unsupported operations. Add stories for variants and async states using the existing mock loader. Run `pnpm build-storybook`, test keyboard navigation and check 320, 390 and 1280 CSS px. Report visual deviations and manual checks separately from automated accessibility results.

[Frontend guide](index.md)
