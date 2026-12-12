---
type: "Research Source Record"
title: "RP01 context evidence and continuity-pattern review"
description: "Rechecks theoretical references and distinguishes Duolingo patterns, local choices and untested claims."
tags: ["references", "report", "continuity"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-06T09:48:10Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D16", "resource": "/docs/decisions/d16.md", "title": "User review and request to inspect references"}, {"id": "P17", "resource": "https://doi.org/10.3389/fpsyg.2017.00422", "title": "Panadero, 2017"}, {"id": "H16", "resource": "https://eprints.whiterose.ac.uk/id/eprint/87431/", "title": "Harkin et al., author repository"}, {"id": "G99", "resource": "https://doi.org/10.1037/0003-066X.54.7.493", "title": "Gollwitzer, 1999"}, {"id": "DU1", "resource": "https://blog.duolingo.com/improving-the-streak/", "title": "Duolingo: Improving the streak"}, {"id": "DU2", "resource": "https://blog.duolingo.com/how-duolingo-streak-builds-habit/", "title": "Duolingo: streak and habit research"}, {"id": "DU3", "resource": "https://research.duolingo.com/papers/yancey.kdd20.pdf", "title": "Yancey and Settles, KDD 2020"}]
---

# RP01 context evidence and continuity-pattern review

Inspected on 2026-12-06. Coverage is the specified sections below, not full critical appraisal of every paper. This extends [the RP00 ledger](rp00-personalization-evidence.md); it does not turn source inspection into local user research.

## Recheck of theoretical foundations

| Source / key | Locator actually read | Review judgment | Transfer limit |
| --- | --- | --- | --- |
| Panadero (2017), `panadero2017` | [Full paper](https://www.frontiersin.org/journals/psychology/articles/10.3389/fpsyg.2017.00422/full), “Zimmerman's Cyclical Phases Model”, Fig. 3 and accompanying paragraphs | Appropriate conceptual basis for planning, execution/self-monitoring and reflection | Review of learning models; not an SWE intervention or proof of the proposed application. Cite as the review's account of the model, not our own discovery. |
| Harkin et al. (2016), `harkin2016` | [University repository](https://eprints.whiterose.ac.uk/id/eprint/87431/), abstract and bibliographic metadata | Supports studying progress monitoring as part of goal pursuit | Findings across studied interventions do not supply our retention targets, skill labels or reminder frequency. PubMed challenged the browser and the publisher PDF failed to reopen this turn; the repository abstract was accessible. |
| Gollwitzer (1999), `gollwitzer1999` | [Author-hosted PDF](https://bpb-us-e1.wpmucdn.com/wp.nyu.edu/dist/c/6235/files/2019/02/gollwitzer-1999-implementation-intentions.pdf), p.493 abstract/opening | Appropriate basis for considering an intended action linked to a concrete situation | Does not establish an ideal task duration, splitting algorithm or re-entry workflow. A scheduled alert alone is not an implementation intention. |

The sources support the conceptual investigation. They do not establish that local SWE learners experience scattered evidence, find current tools inadequate or will return to our platform. Those remain elicitation hypotheses.

## Product patterns: evidence and adaptation

| Source / key | Read locator and source type | Documented pattern | Local adaptation, not a source finding |
| --- | --- | --- | --- |
| Duolingo, `duolingo-streak-design` | [Improving the streak](https://blog.duolingo.com/improving-the-streak/), “Higher goals, lower streaks?” / “An easier way to keep your streak”; first-party product account of an A/B test | Separates the streak-preserving minimum from the daily goal | Consider a small useful continuation action separately from a larger skill objective. No daily cadence or observed retention effect is imported. |
| Duolingo, `duolingo-streak-flexibility` | [The Duolingo Streak Uses Habit Research to Keep You Motivated](https://blog.duolingo.com/how-duolingo-streak-builds-habit/), “But, we all need a little flexibility”; first-party design account | Streak Freeze permits a missed practice day while preserving the streak | Preserve development history and permit plan revision/pause. A plan pause is not the same mechanism as freezing a consecutive-day counter. |
| Kevin P. Yancey and Burr Settles (2020), `yancey2020` | [A Sleeping, Recovering Bandit Algorithm for Optimizing Recurring Notifications](https://research.duolingo.com/papers/yancey.kdd20.pdf), p.1 abstract/introduction; KDD 2020, DOI [10.1145/3394486.3403351](https://doi.org/10.1145/3394486.3403351) | Evaluates adaptive selection of recurring notification templates in Duolingo | Reminder content is a design variable with measurable outcomes. This project has not selected bandits, trained a notification model or established sufficient interaction data. |

Vendor posts are appropriate evidence for described product patterns, with the article's historical scope. They are not independent validations of efficacy. The KDD paper reports its own system and evaluation; no results are transferred to this product and no numerical lifts are used in the report. The [engineering explainer](https://blog.duolingo.com/hi-its-duo-the-ai-behind-the-meme/) links to the paper and was used to locate it; cite the paper for technical claims.

## Claim ledger for RP01 and accepted continuation direction

| Claim | Destination | Basis / status |
| --- | --- | --- |
| Planning, execution and reflection provide a useful conceptual cycle | RP01 paragraph 1; report 1.1 | P17; external conceptual claim |
| Monitoring and concrete action planning are relevant to goal pursuit | RP01 paragraph 2; report 1.1 | H16/G99; external evidence with population limits |
| SWE learners need a continuous link between experience, action and feedback | RP01 paragraph 3; report 1.3 | Local problem hypothesis; not proven by P17/H16 |
| Interruption calls for context recovery and revisable plans | RP00 continuation; report 2.3 | User-accepted design direction informed by DU2; usefulness untested |
| Engagement and competence need separate interpretations | RP00; report 2.3 | Local interpretation/measurement contract; DU1/DU3 describe engagement mechanisms, not SWE proficiency measures |
| The platform outperforms Duolingo or a capable assistant | Nowhere as fact | Unsupported; requires a fair evaluation. Duolingo comparison is about patterns, not direct domain equivalence. |

## Next evidence needed

RP02 compares relevant existing approaches fairly; it is not completed by this focused pattern review. RP03–RP06 turn accepted direction into business rules and acceptance criteria. User elicitation still needs to check concrete episodes: how learners choose next work, what evidence they keep, why plans change, what they do outside the app and how much effort review takes. Do not invent participants, prevalence or interview findings. RP14 must separate plan usefulness, actual follow-through, retained engagement and supported skill interpretations.
