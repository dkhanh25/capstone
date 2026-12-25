---
type: "Playbook"
title: "capstone-fe-api"
description: "Connect an Eterate feature to OpenAPI, Orval hooks, Axios, Query invalidation and shared stateful MSW handlers."
tags: ["team-workflow"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-12-24T16:15:00Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id":"FRONTEND","resource":"/frontend/README.md","title":"Frontend setup"}]
---

# capstone-fe-api

Read [the contract inventory](../../contracts/README.md), PENDING, the relevant specification, fixture and decisions. Confirm operation IDs, session, status codes, ETags, keys and replay behavior. For missing operations follow [contract-first](../backend/contract-first.md). Do not guess production routes.

Run `pnpm api:generate`. Import generated hooks, types and query keys directly. Keep cross-cutting HTTP behavior in the Axios mutator. Never log tokens or evidence. Never attach bearer credentials to another origin. Carry the same idempotency key through an ambiguous retry. Invalidate affected current resources after writes. Preserve historical results and keep job state distinct from HTTP status.

Add a deterministic scenario and handler under frontend/mocks. Reuse the shared fixture, handle applicable errors, and test generated calls with MSW and a real HTTP request. Include session switching and cleanup where relevant. Confirm [mock and browser checks](fe-test.md).

[Frontend guide](index.md)
