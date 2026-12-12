---
type: "Research Source Record"
title: "RP02 related solutions and behavioral evaluation evidence"
description: "Current first-party capability evidence, comparison limits and source-to-claim mapping for RP02."
tags: ["references", "requirements", "feasibility"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-09T15:11:19Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D17", "resource": "/docs/decisions/d17.md", "title": "RP01 approval and RP02 work scope"}, {"id": "RM-AI", "resource": "https://roadmap.sh/ai", "title": "Roadmap AI"}, {"id": "RM-P", "resource": "https://roadmap.sh/projects", "title": "roadmap.sh Project Ideas"}, {"id": "EX-A", "resource": "https://exercism.org/docs/using/feedback/automated", "title": "Exercism automated feedback"}, {"id": "EX-M", "resource": "https://exercism.org/docs/using/feedback/guide-to-being-mentored", "title": "Exercism iterative mentoring"}, {"id": "OA-P", "resource": "https://help.openai.com/en/articles/10169521-projects-in-chatgpt", "title": "OpenAI Projects"}, {"id": "OA-D", "resource": "https://help.openai.com/en/articles/20001530-getting-started-with-your-dot", "title": "OpenAI Dot"}, {"id": "DU", "resource": "https://blog.duolingo.com/improving-the-streak/", "title": "Duolingo streak design"}, {"id": "YN", "resource": "https://research.duolingo.com/papers/yancey.kdd20.pdf", "title": "Duolingo notification research"}, {"id": "CL", "resource": "https://aclanthology.org/2020.acl-main.442/", "title": "Ribeiro et al., CheckList, ACL 2020"}]
---

# RP02 related solutions and behavioral evaluation evidence

Inspected 2026-12-09. This is a **documentation-based comparison**, not an account-based trial or user benchmark. The shared scenario in [RP02](../../report/research/rp02-related-solutions-feasibility.md) is a proposed evaluation fixture, not a claim that it was executed on any platform. Missing documentation is not evidence that a capability is absent.

## Source ledger

| Source / report citation key | Inspected locator | Supported claim | Limits and use |
| --- | --- | --- | --- |
| RM-AI / `roadmap-ai` | [Roadmap AI](https://roadmap.sh/ai), main heading and personalization text; visible Roadmap/Course/Guide/Quiz options | Offers AI-assisted generation with user detail used for personalization | No logged-in generation run. Does not establish quality, evidence attribution or longitudinal state behavior. Do not call roadmap.sh a static-only topic list. |
| RM-P / `roadmap-projects` | [Project Ideas](https://roadmap.sh/projects), introduction, roadmap/difficulty filters and listed tasks | Provides project ideas and solutions organized for practice | No submitted solution reviewed; difficulty labels are not validated personal proficiency levels. |
| EX-A / `exercism-automated` | [Automated Feedback](https://exercism.org/docs/using/feedback/automated), main explanation and CLI subsection | Analyses a submitted solution and attaches feedback to that iteration | Limited to the described submitted-solution workflow. Does not establish analysis accuracy or arbitrary personal-project ingestion. |
| EX-M / `exercism-mentoring` | [Guide to being mentored](https://exercism.org/docs/using/feedback/guide-to-being-mentored), iteration guidance | Describes mentor suggestions followed by further submitted iterations | Human mentoring is not equivalent to LLM feedback. Do not claim a lack of personalized feedback or borrow the volunteer workforce model. |
| OA-P / `openai-projects` | [Projects in ChatGPT](https://help.openai.com/en/articles/10169521-projects-in-chatgpt), Project memory and Memory in projects | Uses project chats/files as context | Feature access/settings vary. No tested claim about our task quality or comparative effort. |
| OA-D / `openai-dot` | [Getting started with your dot](https://help.openai.com/en/articles/20001530-getting-started-with-your-dot), connected apps, scheduled work and memory | Ongoing/proactive work, retained context and scheduled assistance | Makes memory/reminders weak standalone differentiators. Does not prove superior or inferior learning support. No pricing comparison. |
| DU / `duolingo-streak-design` | [Improving the streak](https://blog.duolingo.com/improving-the-streak/), separation of streak and daily goal | Describes a low-friction continuation pattern and vendor experiment | Historical product account; no retention effects or daily cadence transferred. See [RP01 ledger](rp01-context-and-continuity-evidence.md) for flexibility sources. |
| YN / `yancey2020` | [KDD paper](https://research.duolingo.com/papers/yancey.kdd20.pdf), abstract/introduction | Notification-template optimization is evaluated as its own system behavior | No notification-bandit/model-training choice for this project. Engagement is not our competence metric. |
| CL / `checklist2020` | [ACL paper record](https://aclanthology.org/2020.acl-main.442/), abstract and bibliographic record | Proposes behavioral testing of NLP beyond a single aggregate accuracy | Inspires task/failure-oriented evaluation, not an off-the-shelf validated SWE assessment. No benchmark results imported. |

CheckList citation: Marco Tulio Ribeiro, Tongshuang Wu, Carlos Guestrin and Sameer Singh (2020), *Beyond Accuracy: Behavioral Testing of NLP Models with CheckList*, ACL, pp.4902–4912, DOI [10.18653/v1/2020.acl-main.442](https://doi.org/10.18653/v1/2020.acl-main.442). Only the record's abstract was used here; no claim of implementing the paper's tools.

## Interpretation boundaries

The proposed integration of versioned evidence, user decisions, actions, outcomes and plan changes is a **local product/design hypothesis**, not a documented market gap established by these sources. A capable general assistant may reproduce the workflow. The proposed product should be evaluated on setup effort, correction effort, traceability and continuity with equivalent inputs and a well-configured baseline, rather than against an intentionally weak prompt.

The complexity categories in RP02 are **engineering judgments** about unresolved state, data, integration and evaluation obligations. Sources demonstrate relevant patterns and motivate verification; they do not certify an effort estimate. No platform documentation establishes how many weeks this team needs, how much data it can curate, whether a provider meets a target or whether users will return.

## Revisit and missing evidence

- RP03–RP06: finalize scope, criterion meanings, allowed inputs, permissions and measurable quality conditions.
- RP09–RP13: compare architecture/provider/serving options against those drivers; no option is accepted now.
- RP14: prepare labeled development/evaluation cases, test stale/deleted inputs, failed inference and context changes; assess plan usefulness and follow-through separately.
- A later comparative trial must record product/model/configuration/date, equivalent supplied information, baseline setup, human edits, failures and unknown outcomes. It has not been run.
