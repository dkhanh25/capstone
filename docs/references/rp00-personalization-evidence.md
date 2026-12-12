---
type: "Research Source Record"
title: "RP00 personalization, action and continuity evidence"
description: "Claim-level external sources, current assistant baseline, historical context and limits of transfer."
tags: ["references", "personalization", "requirements"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-06T09:48:10Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D16", "resource": "/docs/decisions/d16.md", "title": "RP00 review and source-only reporting workflow"}, {"id": "D15", "resource": "/docs/decisions/d15.md", "title": "Current user direction"}, {"id": "P17", "resource": "https://doi.org/10.3389/fpsyg.2017.00422", "title": "Panadero, 2017"}, {"id": "H16", "resource": "https://doi.org/10.1037/bul0000025", "title": "Harkin et al., 2016"}, {"id": "G99", "resource": "https://doi.org/10.1037/0003-066X.54.7.493", "title": "Gollwitzer, 1999"}, {"id": "OAP", "resource": "https://help.openai.com/en/articles/10169521-projects-in-chatgpt", "title": "OpenAI Projects documentation"}, {"id": "OAD", "resource": "https://help.openai.com/en/articles/20001530-getting-started-with-your-dot", "title": "OpenAI Dot documentation"}]
---

# RP00 personalization, action and continuity evidence

Read on 2026-12-06. This is an internal evidence ledger, not a substitute for citing the original sources in the report. No participant study, competitor trial or model benchmark was performed.

> Follow-up: [RP01 source review](rp01-context-and-continuity-evidence.md) rechecks theory, adds a working repository link for Harkin and Duolingo patterns. [D16](../decisions/d16.md) accepts RP00; pending-review wording below is historical.

## External claims and exact use

| ID / proposed report key | Source and inspected locator | Narrow supported claim | Project inference and limit |
| --- | --- | --- | --- |
| P17 / `panadero2017` | Ernesto Panadero (2017), *A Review of Self-regulated Learning: Six Models and Four Directions for Research*, Frontiers in Psychology 8:422. [Full paper](https://www.frontiersin.org/journals/psychology/articles/10.3389/fpsyg.2017.00422/full), “Zimmerman's Cyclical Phases Model”, Fig. 3 | The reviewed model connects planning, performance/self-monitoring and reflection | Motivates a complete development loop; does not show our platform works for engineers. This is a review, not a new platform experiment. |
| H16 / `harkin2016` | Benjamin Harkin et al. (2016), *Does Monitoring Goal Progress Promote Goal Attainment? A Meta-Analysis of the Experimental Evidence*, Psychological Bulletin 142(2), 198–229. [Publisher PDF](https://www.apa.org/pubs/journals/releases/bul-bul0000025.pdf), p.198 abstract; [indexed abstract](https://pubmed.ncbi.nlm.nih.gov/26479070/) | The meta-analysis reports beneficial average effects of progress-monitoring interventions on goal attainment | Motivates recording/reviewing outcomes; not evidence of SWE proficiency, product retention, an ideal cadence or a need for public sharing. Initial PubMed open challenged the browser; the indexed abstract and publisher PDF were accessible. No full-paper critical appraisal claimed. |
| G99 / `gollwitzer1999` | Peter M. Gollwitzer (1999), *Implementation Intentions: Strong Effects of Simple Plans*, American Psychologist 54(7), 493–503. [Author-hosted PDF](https://bpb-us-e1.wpmucdn.com/wp.nyu.edu/dist/c/6235/files/2019/02/gollwitzer-1999-implementation-intentions.pdf), p.493 abstract and opening discussion | Concrete situational cues can be linked with intended actions | Motivates optional when/where/what planning; does not establish our task size, optimal effort budget or guarantee action after interruption. |
| OAP / `openai-projects` | OpenAI, [Projects in ChatGPT](https://help.openai.com/en/articles/10169521-projects-in-chatgpt), “Memory in projects” | Projects can use retained project context | Persistent context alone is not a defensible differentiator. No claim that an assistant cannot reproduce our workflow. |
| OAD / `openai-dot` | OpenAI, [Getting started with your dot](https://help.openai.com/en/articles/20001530-getting-started-with-your-dot), Overview; Working with your dot; Scheduled tasks; Memory | Dot supports ongoing work, context and scheduled/proactive assistance | Reminders and follow-through are comparison baselines. Documentation is a vendor capability description, not independent learning-effectiveness evidence. No pricing/availability comparison is made. |

## Proposed design claims requiring tests

- A feasible next step adapted to reported constraints reduces planning friction: untested in this population. Compare plans under the same goal/evidence but changed availability; have users judge feasibility and rationale.
- Linking feedback to actual work improves the usefulness of subsequent plans: untested. Compare generic advice against action/result-linked feedback using the same model and supplied information.
- Restoring context and allowing a smaller step helps re-entry: untested. Use an interruption scenario, then an authorized follow-up study. Neither login nor reminder click establishes learning.
- The complete workflow is more convenient than configuring an assistant: untested. RP02/RP14 should compare against a capable persistent assistant with equivalent context, tools and a fair task brief, recording setup effort as well as task outcomes. Do not use a deliberately weak one-shot prompt as the only baseline.

## Historical conversation context checked

Re-read the five accessible user turns in **Chọn đề tài đồ án**, chat `6a4bcab7-d124-83ec-af52-af9d8406ad0e`. The 2026-07-06 turn `58a19704-6825-4ef0-afd4-fc49e72adf3e` described a journal of decisions/failures with AI suggestions; the user also challenged value achievable by ordinary prompting. Existing [chat excerpts](../../report/sources/chat-evidence.md) preserve those locators. This is internal direction, not literature or market evidence.

Also inspected **Personal Memory Platform Plan**, chat `6b0ee1de-e6f0-83ec-8390-ccf6879f4345`, two accessible turns. It concerns a separate capture/retrieval utility; its voice/social-sharing/distribution ideas are not capstone requirements. Attached images and full account history were not reviewed.

## Reference gate

The user's target is one or two relevant external references for each substantive topic. Assess coverage at the level of a meaningful argument/decision; cite near the supported claim. Own scenario values, interface choices and proposed metrics must be labeled as project proposals even when informed by literature. Add missing references through research, never by citing internal plans or borrowing an unread bibliography. These five sources cover RP00 foundations and the assistant baseline; they do not complete RP01/RP02 research, rubric construction or architecture justification.
