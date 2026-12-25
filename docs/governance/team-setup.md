---
type: "Playbook"
title: "Using project skills"
description: "Use project skills through prompts and carry the same instructions to another app."
tags: ["team-workflow"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-10-18T16:16:32+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "User project workflow instructions"}, {"id": "agent-skills", "resource": "https://agentskills.io/specification", "title": "Open Agent Skills specification"}, {"id": "codex-skills", "resource": "https://learn.chatgpt.com/docs/build-skills", "title": "Official Codex skill discovery documentation"}, {"id": "codex-guidance", "resource": "https://learn.chatgpt.com/docs/agent-configuration/agents-md", "title": "Official project instruction discovery documentation"}]
---

# Using project skills

Open this project folder and use its skills through the app's skill selector or an ordinary prompt. No terminal setup, runtime, package installation or local command runner is required.

| Skill | Purpose | Example request |
| --- | --- | --- |
| `capstone-work` | Continue implementation or design with relevant project context | Use capstone-work to implement the requested behavior. |
| `capstone-knowledge` | Capture evidence and update linked knowledge | Use capstone-knowledge to record this finding. |
| `capstone-requirements` | Refine needs, acceptance criteria and traceability | Use capstone-requirements to refine FR05. |
| `capstone-report` | Write Vietnamese report sections from project evidence | Use capstone-report to draft the motivation section. |
| `capstone-handoff` | Prepare unfinished work for the other contributor | Use capstone-handoff to summarize progress and the next step. |

These five core skills are available as local project skills. Their substantive instructions live in [task playbooks](../workflows/index.md), with one set of [shared rules](team-rules.md). [AGENTS.md](../../AGENTS.md) points assistants to these files.

## Antigravity

Antigravity discovers the five core, seven backend and six frontend skills under `.agents/skills/`. Each `.agents/skills/*/SKILL.md` adds an "On Antigravity" pointer to [Antigravity orchestration](antigravity-orchestration.md).

## Claude Code and backend skills

Claude Code discovers skills under `.claude/skills/`, which keeps the plain thin pointers without the Antigravity section. All five core skills are present there, and seven more cover backend work and point at [the backend guide](../backend/index.md): `capstone-domain`, `capstone-backend`, `capstone-contract`, `capstone-api`, `capstone-db`, `capstone-jobs` and `capstone-be-test`. Edit the linked documents rather than the entries, so every app gets the change.

## Frontend skills

Both skill directories include `capstone-frontend`, `capstone-fe-feature`, `capstone-fe-api`, `capstone-fe-ui`, `capstone-fe-form` and `capstone-fe-test`. Start at the [frontend guide](../frontend/index.md) and use [the setup instructions](../../frontend/README.md) for development.

## Moving apps

Carry the project files, including `.agents/skills/` where supported. If an app does not discover the skills, ask it to read `docs/governance/team-rules.md` and the relevant file in `docs/workflows/`. App-specific mention or slash syntax may differ; the Markdown instructions stay the same.

Keep rule bodies in one place. Any app-specific entry file should point to the existing instructions. The skill entry points use the open Agent Skills schema; the knowledge documents use OKF. They do not need executable helpers.

## Working together

Agree on task boundaries and avoid changing the same canonical file at once. Keep stable requirement/decision IDs, update nearby indexes after adding files, and review linked requirements and report views together. Use a handoff when another contributor will resume unfinished work. Share the folder through the version-control process the team chooses; skills do not synchronize separate computers.
