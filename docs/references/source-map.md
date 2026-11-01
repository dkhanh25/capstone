---
type: "Source Register"
title: "Evidence and source map"
description: "Source IDs, locators, authority boundaries and initial scan coverage."
tags: ["references"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-01T09:18:26Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "U20261101", "resource": "/docs/references/elicitation-2026-11-01.md", "title": "User direction and research, 2026-11-01"}, {"id": "S01", "resource": "/report/sources/kick-off-extracted.md", "title": "Historical kick-off proposal"}, {"id": "S02", "resource": "/report/sources/ideation-extracted.md", "title": "Ideation proposal and annotations"}, {"id": "S04", "resource": "/report/sources/chat-evidence.md", "title": "Agenda kick-off project chat excerpts"}, {"id": "S05", "resource": "/report/sources/chat-evidence.md", "title": "Topic-selection project chat excerpts"}, {"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "Current user documentation instructions"}, {"id": "E01", "resource": "https://sfia-online.org/en/sfia-9/sfia-views/software-engineering-competencies", "title": "SFIA software engineering competencies"}, {"id": "E02", "resource": "https://www.onetonline.org/link/details/15-1252.00", "title": "O*NET Software Developers"}, {"id": "E03", "resource": "https://roadmap.sh/backend", "title": "Backend roadmap"}, {"id": "E04", "resource": "https://learn.github.com/", "title": "GitHub Learn"}]
---

# Evidence and source map

## Authority rules

Use the user's explicit, later project decisions over older proposals. Treat assistant-generated text as a proposal unless the user approves the relevant point. External references support descriptions of frameworks or products; they do not prove local user pain, system quality, or project implementation. Per the user's clarification, the existing report is a structural template only and supplies no project evidence.

## Local and chat sources

| ID | Source | Locator and interpretation |
| --- | --- | --- |
| S01 | `[HK261-262] Kick-off meeting.docx` | Original under `report/sources/originals/`; [text extraction](../../report/sources/kick-off-extracted.md). P0005–P0007 old title; P0072–P0188 solution/features; P0213–P0242 historical phase plan; P0255–P0258 academic narrowing note. Historical retrospective proposal. |
| S02 | `Ideation.docx` | Original under `report/sources/originals/`; [text extraction](../../report/sources/ideation-extracted.md). §§15–27 contain Option C; §§29–42 architecture, evaluation, discovery, and next work. Both candidate directions remain open in this document, superseded on selection by S04. |
| S03 | Reserved identifier: old report placeholder | **Structure only, excluded from project evidence.** Retain heading organization as outlined in [the report structure](../../report/report-structure.md). Do not derive project facts, requirements, people, technology, examples, or source-code references from its content or figures. |
| S04 | “Agenda kick-off đồ án” | Chat `6a636c8e-05f0-83ec-9365-80a290f516d2`; five returned turns, no older page indicated. User feedback on narrowing: `64d5fe1e-a70d-4401-85ab-d6e990b7c7af`, 2026-08-07. Explicit Option C selection: `de7d5c55-8459-4784-9b3e-b4723e1f537f`, 2026-08-25. [Retained excerpts](../../report/sources/chat-evidence.md). |
| S05 | “Chọn đề tài đồ án” | Chat `6a4bcab7-d124-83ec-af52-af9d8406ad0e`; five returned turns, no older page indicated. Rejected scenario-authoring burden and merged journaling concepts: `58a19704-6825-4ef0-afd4-fc49e72adf3e`, 2026-07-06. Team/adviser context: July 13 turns. [Retained excerpts](../../report/sources/chat-evidence.md). |
| S06 | Current user instruction | 2026-10-18, current chat `01a14eb4-6794-7d43-a5eb-a2de15d23fca`: scan workspace and chat, English `.md` implementation knowledge in `/docs`, Vietnamese report material in `/report`, prioritize requirement elicitation. |
| S07 | Supporting chats inspected for relevance | “Viết phần 2.1 HCMUT” contains general institutional report content, not a capstone selection decision. “Export memory file” exposes only a content reference, not an actual recoverable memory file. Neither adds project requirements. |

Paragraph IDs in the extracts are XML paragraph positions, not page numbers. Ideation tables are retained as TR rows at the end. Small annotations in S02 include custom competency input (P0370), personal/colleague/family feedback (P0377), linked evidence refresh (P0398), and the need to demonstrate real progress (P0582). Do not discard those when relying on the older chat-generated proposal.

## External primary references checked on 2026-10-18

| ID | Primary page | Supported use |
| --- | --- | --- |
| E01 | [SFIA 9 Software engineering competencies](https://sfia-online.org/en/sfia-9/sfia-views/software-engineering-competencies) | A relevant competency vocabulary; the page calls for adaptation to context. It does not define this product's backend role or student scoring rubric. |
| E02 | [O*NET Software Developers 15-1252.00](https://www.onetonline.org/link/details/15-1252.00) | Occupational tasks, skills, knowledge, and technologies; occupation-level context rather than a Vietnamese junior hiring checklist. |
| E03 | [roadmap.sh Backend](https://roadmap.sh/backend) | A backend learning roadmap to compare topic navigation and use as a candidate activity reference. No claim that it lacks personalization or AI was established. |
| E04 | [GitHub Skills](https://skills.github.com/), currently redirects to [GitHub Learn](https://learn.github.com/) | Candidate reference for practical learning activities. Retrieval exposed limited page text; detailed feature comparison is pending. |

Licensing, redistribution, dataset acquisition, commercial API access, and local-role relevance have not been approved or evaluated. The scan checked reference pages; it did not import their datasets.

## Scan coverage and limits

- Enumerated the workspace. The [project source inventory](../../report/sources/source-inventory.md) retains the two relevant Word documents; placeholder report assets are excluded from project evidence.
- Extracted both DOCX bodies and tables; checked their package media, comments, and external relationships. No embedded media or comments were present. Two external framework destinations occur in Ideation.
- Retained only the placeholder LaTeX heading organization for report planning. Its body, examples, code listings, links, and images are excluded from the knowledge base.
- At the user's request, the placeholder body and 55 old-project images were removed. The school logo remains as a shared presentation asset; `report/main.tex` now loads nine commented structural section files.
- Examined 50 recent chat summaries/titles for relevance and read the two direct project-history chats plus two supporting candidates. Each direct project chat returned five turns with `hasMore=false`. Long assistant text can be truncated by the tool; local Ideation provides the fuller proposal. Readable user turns carry the decisive selection evidence.
- Chat attachment image contents and original email screenshots were not recovered. No exhaustive account-wide or archived-chat search capability was established. No claim is made to have read all chats, original adviser emails, private repositories, live deployments, or remote source code.
- At the initial scan, no `AGENTS.md`, application manifests, or capstone source tree was found in the inspected workspace/ancestor instruction locations. An agent guide was later added as part of the OKF migration. Unrelated personal chats and unrelated projects were not imported into this knowledge base.

## Missing evidence

Update 2026-11-01: [the additional source record](elicitation-2026-11-01.md) retains user clarification and bounded primary-source research on task levels and continued use. D11 confirms the internship-preparation/reflective direction; the generated rubric and retention design remain proposals. No participant or effectiveness evidence was added.

No completed interviews, survey responses, approved functional specification, competency rubric, labeled mapping dataset, architecture decision approval, implementation tests, benchmark runs, or measured user outcomes were found. Keep report statements in proposal tense until these artifacts exist.
