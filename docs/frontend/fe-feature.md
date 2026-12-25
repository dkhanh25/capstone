---
type: "Playbook"
title: "capstone-fe-feature"
description: "Build or revise an Eterate route, feature page, client state or user flow with TanStack Router, Query and Zustand."
tags: ["team-workflow"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-12-24T16:15:00Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id":"FRONTEND","resource":"/frontend/README.md","title":"Frontend setup"}]
---

# capstone-fe-feature

Find the FR acceptance cases and the matching use case, state transitions and design frame. Inspect [Goals](../../frontend/src/features/goals/index.ts) first. Name the intended role and behavior on empty data, denied access, failure, retry and return.

Keep route files thin. Validate search parameters with Zod and reuse generated query options for prefetch. Colocate page-only components, hooks, schemas and helpers below the page. Move them to feature level when shared. Use kebab-case filenames, named exports, explicit index.ts entry points and sibling imports inside each directory. Never reach into another feature's internals.

Query owns resources, Router owns navigable filters and cursors, Zustand owns cross-screen selections by ID, and React owns local interaction. Clear stale state on identity change. Follow [API](fe-api.md), [UI](fe-ui.md) and [tests](fe-test.md) before finishing.

[Frontend guide](index.md)
