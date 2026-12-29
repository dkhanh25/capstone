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

## Shared pieces to reuse

- **Never show an ID.** Use `useRevisionNames` for evidence, `useConditionNames` for conditions and the criterion title from the goal. Show a date and a result instead of an assessment ID. `assessmentSource` hides the provider's model name; the assessment panel still says that content goes to an external AI service.
- Forms and confirmations use `ModalContent`, `ModalBody` and `ModalFooter`. They open in the center, fill the screen on phones and keep the buttons in view. Side sheets remain only for the phone menu.
- Use `Facts` for label and value pairs and `Status` for a state. Do not join facts with "·".
- Dropdowns are native `select` elements styled in app.css with `appearance: base-select`. Chrome and Edge show the styled list; other browsers show their own.
- The app has one light theme. `dark:` utilities do nothing unless an ancestor has the `dark` class.
- One filled button per view or card. A disabled action says next to it what is missing.

[Frontend guide](index.md)
