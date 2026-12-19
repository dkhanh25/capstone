---
type: "Project Brief"
title: "Project brief"
description: "Current product direction, team context, scope proposals and known evidence limits."
tags: ["project"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T10:35:39+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D20", "resource": "/docs/decisions/d20.md", "title": "RP04 functional scope proposal"}, {"id": "D19", "resource": "/docs/decisions/d19.md", "title": "Explicit RP03 approval"}, {"id": "D18", "resource": "/docs/decisions/d18.md", "title": "RP02/B approved and full design documentation required"}, {"id": "D17", "resource": "/docs/decisions/d17.md", "title": "RP01 approved and RP02 feasibility requested"}, {"id": "D16", "resource": "/docs/decisions/d16.md", "title": "RP00 review and source-only reporting workflow"}, {"id": "D15", "resource": "/docs/decisions/d15.md", "title": "RP00 audience, goal and personalization direction"}, {"id": "D14", "resource": "/docs/decisions/d14.md", "title": "Complete report and incremental execution, 2026-12-06"}, {"title": "Requirements baseline 1.0", "id": "B1", "resource": "/docs/requirements/baseline-v1.md"}, {"id": "U20261101", "resource": "/docs/references/elicitation-2026-11-01.md", "title": "User direction and research, 2026-11-01"}, {"id": "S01", "resource": "/report/sources/kick-off-extracted.md", "title": "Historical kick-off proposal"}, {"id": "S02", "resource": "/report/sources/ideation-extracted.md", "title": "Ideation proposal and annotations"}, {"id": "S04", "resource": "/report/sources/chat-evidence.md", "title": "Agenda kick-off project chat excerpts"}, {"id": "S05", "resource": "/report/sources/chat-evidence.md", "title": "Topic-selection project chat excerpts"}]
---

# Project brief

> Current direction: [D14](../decisions/d14.md), [report roadmap](report-roadmap.md) and [execution plan](../../report/execution-plan.md). One complete product/report; delivery slices are not final scope.

## Current product

**Confirmed direction — S04, turn `de7d5c55-8459-4784-9b3e-b4723e1f537f`, 2026-08-25:** the team selected Option C after consulting the supervisor.

Working English name: **Personalized Software Engineering Skill Development Platform**. This is a descriptive working name, not a verified school registration title. The latest drafted Vietnamese overview is retained in [chat evidence](../../report/sources/chat-evidence.md).

Under [D15](../decisions/d15.md), the platform supports students and working engineers developing SWE skills. Goals may concern a role or a specific skill; The product is framed within Software Engineering skills without prescribing a role or career stage. The central outcome is a personalized cycle linking goals/context, experience/evidence, feasible action, feedback and plan revision. AI assists semantic interpretation, skill extraction, mapping, and explanation inside a complete software product.

Core product loop:

`Goal and current context → experience/evidence → interpretation → feasible action → result/feedback → review → revised plan or pause`

## Team and academic context

S01 identifies two members: **Trần Võ Đại Khánh** and **Phạm Hoàng Nam**. At the time of that document, Khánh was described as a fresher software engineer at NAB Innovation Centre Vietnam, and Nam as a backend engineer intern at FPT Software. These are historical self-descriptions, not verified current employment.

S05 records a request to approach **Trương Tuấn Anh**, the user's class adviser for **CN23KHM1**, for Đồ án Chuyên ngành and Đồ án Tốt nghiệp over two semesters. Later user messages report supervisor consultation; no signed supervision acceptance or official registration form was found.

The user reports that the pair have worked on many assignments together and that their recent integrated and multidisciplinary projects scored at least 9.0. Their emphasis is Software Engineering, a usable product, controlled scope, and AI as a supporting component. A 6–8 month horizon appears in planning discussions; exact deadlines and semester allocation remain unknown.

## Problem and intended value

Source hypothesis — S02 §§15–20: students may know their desired role yet struggle to translate it into concrete competencies, map scattered experience to those competencies, identify defensible gaps, and choose useful next actions. A course list or unstructured conversation alone does not establish an evidence history or an assessment basis.

The product should answer:

- What does my goal concern, and which source-backed criteria are relevant?
- What have I demonstrated, and where is the evidence?
- What is missing, uncertain, or outdated?
- What should I do next within my constraints?
- What changed after I completed an activity or added evidence?

These needs remain product hypotheses; no completed learner study is established. Inactivity does not prove no learning occurred, nor erase saved history. Without new signals, current circumstances and new competence cannot be inferred.

## Complete-product scope review

[D15](../decisions/d15.md) supersedes D11's exclusive internship-audience boundary while retaining evidence/uncertainty principles. [D14](../decisions/d14.md) requires a complete report. [D16](../decisions/d16.md) records acceptance of [RP00](../../report/research/rp00-product-charter.md) at charter level. Personalization, result-linked feedback and continuation are accepted directions for specification; detailed FR/NFR remain open. [D17](../decisions/d17.md) records RP01 approval. [D18](../decisions/d18.md) accepts RP02 and direction B. All committed capabilities require full requirements/design/diagram coverage independent of implementation. [D19](../decisions/d19.md) accepts [RP03](../../report/research/rp03-actors-domain-rules.md) actor/permission/domain rules; [D21](../decisions/d21.md) accepts [RP04](../../report/research/rp04-functional-requirements.md) detailed FR/AC; [D23](../decisions/d23.md) accepts RP05 semantics; [D25](../decisions/d25.md) accepts the RP06 baseline; [D27](../decisions/d27.md) accepts RP07; [D28](../decisions/d28.md) resumes RP08 and its [35 analysis views](../../report/research/rp08-diagram-review.md) await individual review; [the completeness register](report-completeness.md) tracks unfinished artifacts.

RP00–RP04 in the [execution plan](../../report/execution-plan.md) establish the product charter and review every FR01–FR16 disposition. The individual FR records now carry the approved RP04 contracts and explicit FR14 exclusion; earlier 1.0/1.1 records are historical. Current functional traceability and verification groups are updated, but NFR target review, rubric content publication, full UC/diagram/design/test artifacts remain explicit work at their milestones. No new human approval is inferred.

The [inference proposal](../architecture/inference-prototype.md) remains a candidate for exact evidence attribution, validation and reusable inputs. No provider, runtime, Feature Store product or architecture has been selected. Training or publishing a personal model registry is outside the stated direction.

Avoid adding a course marketplace, general chatbot, social network, enterprise team management or all career paths simply to fill chapters. Confirm the necessary final-product boundaries in RP00–RP04. Catalog breadth, imports, reminders, feedback and custom criteria require explicit disposition rather than automatic restoration or exclusion.

## What is actually present

The original folder contained two DOCX documents, one placeholder LaTeX report and its image assets, and an empty `docs` directory. No application source code was present. The current evidence establishes a chosen product direction and a rich proposal, but not an implemented platform, validated competency dataset, completed research study, or final technology stack.


RP08 review update (D30): named vertical swimlanes and complete main.tex output are prepared before the user compiles on the platform. No advance per-diagram/Q1–Q4 gate; later RPs retain paired review. [Drawing standard](../governance/activity-diagram-standard.md).
