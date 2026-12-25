---
type: "Playbook"
title: "capstone-fe-form"
description: "Implement Eterate typed forms, validation, error handling and draft retention with TanStack Form and Zod."
tags: ["team-workflow"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-12-24T16:15:00Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id":"FRONTEND","resource":"/frontend/README.md","title":"Frontend setup"}]
---

# capstone-fe-form

Start with the matching request schema, validation fixture, FR and [form examples](../../frontend/src/components/forms/fields.stories.tsx). Use generated DTOs and define Zod validation where user input needs it. Keep form state local. Map unknown vs empty values explicitly. Reuse label, control and error associations from the shared fields.

Disable repeat submits while pending. Map validation pointers to fields, focus the first error and preserve drafts on 409, 412, 422 and transport errors. Retain the original submission key for an uncertain result. Never silently replace a newer server revision. Clear drafts when access ends. Test valid, invalid, conflict and retry cases with user-event, then verify keyboard behavior in Storybook.

[Frontend guide](index.md)
