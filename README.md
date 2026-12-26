---
type: "Project Entry"
title: "Capstone workspace"
description: "Capstone workspace."
tags: ["knowledge-maintenance"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T10:35:39+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "User documentation instructions"}]
---

# Capstone workspace

Repository: [dkhanh25/capstone](https://github.com/dkhanh25/capstone).

**Current checkpoint:** RP00–RP07 approved; RP08 has 35 draft analysis diagrams ready for compiled-report review under D30 under D28/D29. Start at [REVIEW.md](REVIEW.md), then [accepted decisions](docs/decisions/approved-direction.md). The backend and frontend are partly implemented and run at `https://eterate.dpdns.org`. See [progress per requirement](report/requirement-traceability.md#tiến-độ-hiện-thực) and the [backend tickets](docs/project/tickets.md). Quality targets and model quality have not been measured.

**API contracts:** [status by folder](contracts/README.md). Khánh, please read [the open points](contracts/PENDING.md) and remind Nam to settle them.

Start at [the knowledge bundle index](index.md). This repository uses Open Knowledge Format v0.2 with English technical knowledge and Vietnamese report material.

- [English project knowledge](docs/index.md): scope, decisions, individual requirements, domain, architecture, research and sources.
- [Vietnamese report workspace](report/index.md): single-file LaTeX report for Prism, research instruments, source evidence and historical traceability.
- [Project skills](docs/governance/team-setup.md): shared rules and five prompt-based workflows.
- [Contribution workflow](docs/governance/contributing.md): adding, reviewing, linking and maintaining knowledge.

The selected direction is a personalized Software Engineering competency and skill-development platform, chosen on 25 August 2026. See [the recorded decision](docs/decisions/d06.md). No application source code was found in the initial scan. The old report content has been removed; only its report structure and school logo remain.


RP08 review entry: [35 compiled-report review guide](report/research/rp08-diagram-review.md). [Images for Prism](report/images/rp08/index.md) and [AC/flow coverage](report/research/rp08-coverage.md).


RP08 review update (D30): named vertical swimlanes and complete main.tex output are prepared before the user compiles on the platform. No advance per-diagram/Q1–Q4 gate; later RPs retain paired review. [Drawing standard](docs/governance/activity-diagram-standard.md).
