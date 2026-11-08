---
type: "Source Record"
title: "Inference scope and MLOps context"
description: "Current user direction and serving reference."
tags: ["requirements"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-07T08:59:50.657Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id":"B11","resource":"codex-thread:01a14fce-2124-7922-85a6-3366ce831855","title":"Scope refinement and design rationale"}]
---

# Inference scope and MLOps context

Current conversation, user clarification on 2026-11-07: retain more product capabilities, reduce peripheral constraints, consider Feature Store and Model Inference, and stop at integrating existing models rather than building and publishing a model or registry.

The related conversation “Soạn phần MLOps 3.3 và 4” (thread 6ae5c7f2-5008-83ec-9849-0ae4a959ffe9) supplied coursework context around serving, Sidecar, Queue and architecture decisions. The accessible turns contain report discussion; they do not establish production experience or import any prior project architecture into this project.

[Feast architecture: Feature Serving and Model Inference](https://docs.feast.dev/master/getting-started/architecture/model-inference), consulted 2026-11-07, distinguishes serving patterns with and without online features. It informs the comparison only; Feast is not selected.
