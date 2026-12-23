---
type: "Playbook"
title: "Antigravity orchestration"
description: "How Antigravity orchestrates the 12 capstone skills across planning and execution turns."
tags: ["team-workflow"]
status: "draft"
generated: {"by": "antigravity/claude-opus-5.5", "at": "2026-12-23T10:08:23+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "User project workflow instructions"}]
---

# Antigravity orchestration

Canonical pairing for the thin skill entries under `.agents/skills/`. Substantive domain, backend and workflow rules stay in [shared team rules](team-rules.md), [task playbooks](../workflows/index.md) and [the backend guide](../backend/index.md).

## Planning turn

Load the selected skill and only the documents it links. Settle the relevant FR/UC/contract IDs, target files, ordered case list and verification commands before handing off to execution. End the plan with a "Re-plan if" list. Delegate wide read-only surveys (for example, the domain map plus several canonical records) to a `research` subagent.

## Execution turn

Follow the written plan and its checks. Hand back to planning on any of these:
- an unresolved specification gap;
- a contract change the plan did not list;
- a failing test whose only fix would weaken an assertion or edit the contract;
- destructive SQL or editing a shared migration;
- a paid provider call or a change to the job table or shared fixture;
- a change to a file another contributor is editing.

## Parallel work

Independent read-only research and independent test groups may run in parallel. Never let two agents edit the same canonical record, index or migration at the same time.

## Shell

This workspace runs Windows PowerShell 5.1: do not use `&&`; chain steps with `;` and check `$LASTEXITCODE`. Run Maven as `.\mvnw.cmd` from `backend/`. Testcontainers needs Docker running.

## Reporting

Quote real build and test output, including counts and failures, and explicitly list anything skipped, following [shared team rules](team-rules.md).

## Skill map

Typical backend chain: `capstone-domain` → `capstone-contract` → `capstone-api` (+ `capstone-db` / `capstone-jobs`) → `capstone-be-test`, with `capstone-backend` conventions applying throughout. Use `capstone-knowledge`, `capstone-requirements` and `capstone-report` for documentation work, `capstone-work` for general scoped work, and `capstone-handoff` when transferring unfinished work.

| Skill | Role |
| --- | --- |
| `capstone-domain` | Map FR/UC/BR/ST rules, ownership and spec gaps |
| `capstone-contract` | Write OpenAPI 3.1 contract and fixtures under `contracts/` |
| `capstone-api` | Implement an endpoint slice end to end from its contract |
| `capstone-db` | Manage PostgreSQL schema, Flyway migrations, entities and queries |
| `capstone-jobs` | Implement durable jobs, inference admission, leases and adapters |
| `capstone-be-test` | Write, run and debug contract, DB, concurrency and clock tests |
| `capstone-backend` | Apply Java, Spring Boot, security, error and logging conventions |
| `capstone-work` | Continue scoped design or implementation work |
| `capstone-knowledge` | Capture evidence and maintain OKF records and links |
| `capstone-requirements` | Refine needs, acceptance criteria and traceability |
| `capstone-report` | Draft or revise the Vietnamese LaTeX report from evidence |
| `capstone-handoff` | Record unfinished work state and next action in the repo |
