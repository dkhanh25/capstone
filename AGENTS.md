---
type: "Agent Guide"
title: "Contributor and agent entry point"
description: "Thin assistant entry point to shared rules and prompt-based project skills."
tags: ["knowledge-maintenance"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-10-18T16:16:32+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "User documentation instructions"}]
---

# Project assistant entry point

Read [shared team rules](docs/governance/team-rules.md), then load only the relevant [task playbook](docs/workflows/index.md). Start from [the bundle index](index.md) and follow links to the requested FR/NFR/D record.

Use `capstone-work`, `capstone-knowledge`, `capstone-requirements`, `capstone-report` or `capstone-handoff` through the app's skill selector, or ask the assistant to read the corresponding playbook directly. Backend skills (`capstone-domain`, `capstone-backend`, `capstone-contract`, `capstone-api`, `capstone-db`, `capstone-jobs`, `capstone-be-test`) also exist. See [team setup](docs/governance/team-setup.md).

For Java, API, database or job work start at [the backend guide](docs/backend/index.md).

For React, UI, generated API clients, mock scenarios and browser tests start at [the frontend guide](docs/frontend/index.md). See [development commands](frontend/README.md) for the application toolchain.

These are prompt-based instructions. No local command runner, dependency installation or runtime is needed. Keep substantive rules in the shared files rather than copying them into app-specific configuration.
