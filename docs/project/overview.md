---
type: "Project Brief"
title: "Project brief"
description: "Current product direction, team context, scope proposals and known evidence limits."
tags: ["project"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-08T17:22:54.039Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"title":"Requirements baseline 1.0","id":"B1","resource":"/docs/requirements/baseline-v1.md"},{"id":"U20261101","resource":"/docs/references/elicitation-2026-11-01.md","title":"User direction and research, 2026-11-01"},{"id":"S01","resource":"/report/sources/kick-off-extracted.md","title":"Historical kick-off proposal"},{"id":"S02","resource":"/report/sources/ideation-extracted.md","title":"Ideation proposal and annotations"},{"id":"S04","resource":"/report/sources/chat-evidence.md","title":"Agenda kick-off project chat excerpts"},{"id":"S05","resource":"/report/sources/chat-evidence.md","title":"Topic-selection project chat excerpts"}]
---

# Project brief

> Prototype scope 1.1: [current baseline](../requirements/baseline-v1-1.md) and [inference proposal](../architecture/inference-prototype.md).

## Current product

**Confirmed direction — S04, turn `de7d5c55-8459-4784-9b3e-b4723e1f537f`, 2026-08-25:** the team selected Option C after consulting the supervisor.

Working English name: **Personalized Software Engineering Skill Development Platform**. This is a descriptive working name, not a verified school registration title. The latest drafted Vietnamese overview is retained in [chat evidence](../../report/sources/chat-evidence.md).

The platform helps CS/IT students choose a Software Engineering career goal, understand the corresponding competencies, organize evidence from projects and experience, identify gaps, create a development plan, and reassess progress as evidence changes. AI assists semantic interpretation, skill extraction, mapping, and explanation inside a complete software product.

Core product loop:

`Career goal → role competencies → personal evidence → assessment → gap → development plan → action → new evidence → reassessment`

## Team and academic context

S01 identifies two members: **Trần Võ Đại Khánh** and **Phạm Hoàng Nam**. At the time of that document, Khánh was described as a fresher software engineer at NAB Innovation Centre Vietnam, and Nam as a backend engineer intern at FPT Software. These are historical self-descriptions, not verified current employment.

S05 records a request to approach **Trương Tuấn Anh**, the user's class adviser for **CN23KHM1**, for Đồ án Chuyên ngành and Đồ án Tốt nghiệp over two semesters. Later user messages report supervisor consultation; no signed supervision acceptance or official registration form was found.

The user reports that the pair have worked on many assignments together and that their recent integrated and multidisciplinary projects scored at least 9.0. Their emphasis is Software Engineering, a usable product, controlled scope, and AI as a supporting component. A 6–8 month horizon appears in planning discussions; exact deadlines and semester allocation remain unknown.

## Problem and intended value

Source hypothesis — S02 §§15–20: students may know their desired role yet struggle to translate it into concrete competencies, map scattered experience to those competencies, identify defensible gaps, and choose useful next actions. A course list or unstructured conversation alone does not establish an evidence history or an assessment basis.

The product should answer:

- What does my target role require, according to which source and version?
- What have I demonstrated, and where is the evidence?
- What is missing, uncertain, or outdated?
- What should I do next within my constraints?
- What changed after I completed an activity or added evidence?

These needs are product hypotheses; no completed student interviews were found.

## Scope baseline

[D11](../decisions/d11.md) records the internship-preparation direction. Under [D13](../decisions/d13.md), the current prototype focuses on one Backend internship goal, manual evidence, and the BE01, BE02 and BE07 demo rubric. The retained functional records are FR01–FR09 and FR15–FR16. FR10–FR14 and the production lifecycle covered by NFR07 are deferred. The [baseline](../requirements/baseline-v1-1.md) specifies the working acceptance conditions. [Baseline 1.0](../requirements/baseline-v1.md) and [D12](../decisions/d12.md) preserve the broader historical scope.

The [inference proposal](../architecture/inference-prototype.md) covers model suggestions grounded in exact evidence spans, deterministic validation and reusable inputs. Provider, runtime and empirical validation remain open.

Boundaries to retain unless deliberately revised: a complete course marketplace, general chatbot or AI coach, training a foundation model, social network, enterprise team management, all Software Engineering career paths at once, and the academic GPA/curriculum planner are outside the proposed MVP. Some exclusions originated in the old retrospective proposal; they remain recommendations rather than a newly approved specification.

## What is actually present

The original folder contained two DOCX documents, one placeholder LaTeX report and its image assets, and an empty `docs` directory. No application source code was present. The current evidence establishes a chosen product direction and a rich proposal, but not an implemented platform, validated competency dataset, completed research study, or final technology stack.
