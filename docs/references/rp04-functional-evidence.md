---
type: "Research Source Record"
title: "RP04 requirement quality and functional evidence map"
description: "Separates requirement-writing guidance, product-pattern evidence and local functional choices."
tags: ["references", "requirements", "RP04"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-09T17:00:18Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D19", "resource": "/docs/decisions/d19.md", "title": "RP03 approval"}, {"id": "NASA", "resource": "https://www.nasa.gov/reference/appendix-c-how-to-write-a-good-requirement/", "title": "NASA Systems Engineering Handbook, Appendix C"}, {"id": "AUTH", "resource": "https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html", "title": "OWASP Authorization"}, {"id": "PROV", "resource": "https://www.w3.org/TR/prov-o/", "title": "W3C PROV-O"}, {"id": "RP00R", "resource": "/docs/references/rp00-personalization-evidence.md", "title": "Inspected learning/goal foundations"}, {"id": "RP01R", "resource": "/docs/references/rp01-context-and-continuity-evidence.md", "title": "Theory and continuity-pattern review"}, {"id": "RP02R", "resource": "/docs/references/rp02-related-solutions-evidence.md", "title": "Related products and behavioral verification"}]
---

# RP04 requirement quality and functional evidence map

Current drafting date: 2026-12-10 Asia/Bangkok. Newly inspected sources and locators are identified below; earlier papers/product patterns retain their previously documented inspection dates. No user-study, implementation or executed acceptance result is established.

## Writing and verification basis

[NASA Appendix C](https://www.nasa.gov/reference/appendix-c-how-to-write-a-good-requirement/), C.2–C.4, was inspected for active product requirements, separation from implementation choices, rationale, consistency, unique references, traceability and verifiability. This motivates observable conditions and explicit assumptions. It is general engineering guidance, not a mandatory university template or endorsement of this product scope.

[OWASP Authorization](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html), least privilege/deny-by-default/per-request checks, and [PROV-O](https://www.w3.org/TR/prov-o/), §3.1 attribution/derivation concepts, were reopened. The narrow claims match the RP03 ledger; neither dictates our UI, schema, provider or educational rules.

## Functional source-to-choice map

| IDs used in records | Source / retained locator | Informs | Does not establish |
| --- | --- | --- | --- |
| AUTH | OWASP, sections above | FR01/04/11/12/15 ownership/action boundaries | Necessity of a particular role model, access mechanism or retention period |
| PROV | W3C PROV-O §3.1 | FR01/03–07/09–12/14/15 attribution, revisions and dependency rationale | Authenticity of evidence, mastery, RDF adoption or our exact lifecycle |
| P17 | [Panadero 2017](https://doi.org/10.3389/fpsyg.2017.00422), cyclical-model section; inspected in RP00/RP01 | FR02/03/07/08/10/16 planning/reflection cycle | Multiple-goal cardinality or validated usefulness of this app |
| G99 | [Gollwitzer 1999](https://doi.org/10.1037/0003-066X.54.7.493), abstract/opening; RP00/RP01 | FR02/08 concrete intended actions and context | Optimal task count, duration or scheduling algorithm |
| H16 | [Harkin et al. 2016](https://eprints.whiterose.ac.uk/id/eprint/87431/), repository abstract; RP01 | FR09/16 progress review | Guaranteed skill growth, retention or reminder frequency |
| DU / YN | [Duolingo streak design](https://blog.duolingo.com/improving-the-streak/) and [Yancey–Settles KDD 2020](https://doi.org/10.1145/3394486.3403351), earlier ledgers | FR13 controlled continuation and measurable reminder behavior | Our email choice, weekly cadence, timing SLA or need to train a bandit |
| CL | [Ribeiro et al. 2020, CheckList](https://aclanthology.org/2020.acl-main.442/), abstract inspected in RP02 | FR05/06 failure- and behavior-oriented verification | Criterion semantic validity or a measured quality threshold |

The FR statements and acceptance conditions are original project proposals grounded in approved needs/rules and these references. “Multiple goals,” bounded private criteria/opinions, email delivery and excluding automatic import are assistant-authored scope choices for review, not findings proven by the cited sources. Internal D/FR/BR files provide project provenance only; cite the external source itself in academic prose.

## Numeric assumptions and synchronization

No fixed catalog breadth, active-goal/action cap, input size, retry count, latency/cost ceiling, retention period or accuracy percentage from the former baselines is silently carried forward. RP05 supplies the criterion/rubric content; RP06 supplies justified quantitative conditions and supported limits; RP10–RP15 specify mechanisms and evaluation. The functional behaviors below can be reviewed now, while their quantitative quality obligations remain visible rather than being labeled complete.

Old AC labels are meaningful only in their original specification context. The current canonical text is the RP04 proposal; old AT/appendix counts do not establish its test coverage. The current traceability and functional verification view explicitly identify all included ACs and the excluded FR14 boundary.
