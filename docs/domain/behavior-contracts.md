---
type: "Domain Contract"
title: "Actors, terms and business rules for the complete development cycle"
description: "RP03 ownership, interpretation boundaries and lifecycle effects before detailed requirements and design."
tags: ["domain", "requirements", "RP03"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T08:33:30+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "mixed"
sources: [{"id": "D19", "resource": "/docs/decisions/d19.md", "title": "Explicit RP03 approval"}, {"id": "D18", "resource": "/docs/decisions/d18.md", "title": "Complete coverage obligation and RP03 work"}, {"id": "RP03R", "resource": "/docs/references/rp03-domain-and-authorization-evidence.md", "title": "External foundations and limits"}]
---

# Actors, terms and business rules for the complete development cycle

**User-approved RP03 contract under [D19](../decisions/d19.md)**; detailed ACs, physical schema and implementation remain separate. [Vietnamese review](../../report/research/rp03-actors-domain-rules.md) shares these meanings. Historical counts/role/cadence assumptions in model.md are not current authority.

## Stakeholders, actors and permissions

Stakeholders: SWE learner, catalog maintainer, development/operations team, supervisor/evaluator and external providers. Stakeholder status grants no system access.

Actors accepted at RP03: A01 Learner, primary; A02 Catalog operator, publication role; A03 Inference service, supporting external system; A04 Notification delivery service, conditional on the chosen channel. A person can have A01/A02 roles with separate permissions. Scheduler is internal behavior, not automatically an actor. Mentor/connector roles await FR11–FR14 disposition; anonymous/public-catalog access awaits RP04.

Actor-as-role is supported by [Eclipse UML2](https://download.eclipse.org/modeling/mdt/uml2/javadoc/5.5.0/org/eclipse/uml2/uml/Actor.html). The role set is accepted at RP03; conditional roles and permissions retain their stated boundaries. [OWASP](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html) informs least privilege and per-request authorization, not a technology choice.

| Resource/action | A01 learner | A02 catalog operator | A03 inference / A04 delivery |
| --- | --- | --- | --- |
| Private goal/context/evidence/result/plan | Own records under lifecycle rules | No access via catalog role | A03: selected input of authorized operation; A04: delivery fields only, no evidence/assessment body |
| Review proposal / revise plan | Owner decides | Cannot decide for owner | Suggestions/status only |
| Catalog/source rationale | Read/select published version | Draft/review/publish/retire through controlled workflow | A03 receives relevant criteria; neither service publishes |
| Reminder preferences | Own enable/pause/snooze/disable | No access via catalog role | Cannot enable preferences; only execute authorized delivery |
| Export/deletion | Owner request, exact verification/lifecycle later | No broad private export | No account lifecycle authority |

No support/admin private browsing is granted implicitly. Provider retention and diagnostic access require explicit later design; application permissions do not prove provider behavior.

## Glossary

| ID | Term | Meaning / distinction |
| --- | --- | --- |
| T01 | Goal | Desired SWE development outcome, role- or skill-oriented; multiple-goal policy open |
| T02 | Context | Revisable user statements about availability, priorities and obstacles, not inferred facts |
| T03 | Competency / criterion | Skill area / observable condition considered for it, not automatically a job pass mark |
| T04 | Catalog version | Published criteria, sources and adaptation rationale; changes distinguish versions |
| T05 | Evidence revision | Attributed experience/text/artifact information with contribution/context and revision; a link is not proof of fetched content |
| T06 | Mapping | Proposed/reviewed criterion-to-span association with reason/origin; acceptance is not mastery verification |
| T07 | Assessment | Qualified interpretation over selected goal/criteria/evidence revisions and method |
| T08 | Gap / uncertainty | Target-relative unmet or unclear condition, not a permanent personal label |
| T09 | Plan / action | Organized next-work view / task with reason, expected output and completion condition |
| T10 | Result | User-reported/submitted outcome; observed-versus-reported status remains visible |
| T11 | Review | Considering results/context to retain/revise/replace/pause work, even without a new artifact |
| T12 | Usefulness feedback | User judgment of a suggestion/activity, not skill evidence |
| T13 | Support status | Supported/partial/insufficient/conflicting in selected scope, not probability or universal skill level |
| T14 | Currentness | Match to current inputs/method: current/stale/historical/redacted, separate from support |

[W3C PROV-O](https://www.w3.org/TR/prov-o/), §3.1, informs separation of entities, activities, responsibility and derivation. Local terms do not require an ontology implementation.

## Business rules accepted at RP03

Retain BR01–BR10 identities from the inventory while removing old scope restrictions. New rules do not reinstate historical numerical targets.

| ID | Rule | Affected inventory |
| --- | --- | --- |
| BR01 | Technology mention/link/self-rating alone establishes neither competence nor readiness. | FR04–FR07, NFR09 |
| BR02 | Missing evidence is unknown in selected scope; unselected evidence is not assessed. | FR05–FR07 |
| BR03 | AI suggestions, human corrections, self-report, outside opinions and artifacts retain separate attribution. | FR04–FR06, FR09–FR11 |
| BR04 | Model prose cannot change permissions, catalog IDs, owner decisions or lifecycle contracts. | FR05–FR08, NFR01/NFR08 |
| BR05 | Personal focus does not alter a published shared catalog; custom criteria need separate identity if chosen. | FR02–FR03, FR12/FR15 |
| BR06 | Interpretations pin inputs/method; history cannot restore deleted private content merely to preserve a snapshot. | FR04/FR09, NFR04/NFR07 |
| BR07 | Activity completion, evidence coverage, interpretation and actual skill change are distinct. | FR06/FR09–FR10 |
| BR08 | Interpretations are target-relative, not certification or guaranteed employment. | FR06–FR07, NFR02/NFR09 |
| BR09 | Login, inactivity, reminder click and elapsed time alone change no skill interpretation. | FR09/FR13/FR16 |
| BR10 | Source knowledge and project-authored level labels/adaptations are distinguished. | FR03/FR06/FR15 |
| BR11 | User controls context/action changes; revised plans record what changed/why rather than rewrite history. | FR02/FR08–FR09/FR16 |
| BR12 | Input/goal/criterion/method changes check actual dependencies. Affected outputs become stale; unaffected findings can remain current. Late output cannot become current against changed inputs. | FR04–FR09, NFR03/NFR04 |
| BR13 | New shared-catalog use selects published content. Version/method changes are explicit; reinterpretation alone is not learning gain. | FR03/FR09/FR15 |
| BR14 | Reminders follow owner preferences; pause/disable cancels future delivery under defined boundaries. Missed checkpoints do not become task debt. | FR13/FR16 |
| BR15 | Direct and derived private resources remain owner-scoped; catalog operation grants no private-evidence access. | FR01/FR04/FR15, NFR01 |
| BR16 | Identify unsupported goals/criteria; manual planning can remain useful, but no source-backed assessment is invented. | FR02–FR03/FR06/FR08 |

These project rules are user-approved under D19, not mandated or efficacy-certified by PROV/OWASP. Exact transitions and test conditions are refined at RP04–RP06.

## Lifecycle and change effects

- Goal: active/paused/closed with revision history; cardinality/transitions await RP04. Context changes can revise a plan without a new assessment.
- Mapping: proposed with confirmed/corrected/rejected owner decision; preserve proposal and correction attribution.
- Action: planned/in_progress/blocked/completed/skipped/paused. Completion records outcome, not skill promotion; reopen/resume needs UC/AC.
- Inference run: pending/succeeded/failed/canceled. Processing failure differs from a valid insufficient-evidence result.
- Assessment: support and currentness are separate dimensions; changed availability does not invalidate every skill interpretation.
- Catalog: draft/published/retired. Publication and existing-user version migration are separate; do not silently rewrite history.
- Evidence deletion: remove active access and invalidate/redact dependent content according to scope. Export/backup/provider retention remain RP06/RP10/RP15 work; no prior hour/day thresholds are approved here.

## Review and synchronization

Accepted RP03 review cases: catalog operator attempts private access; user disputes a mapping; changed availability revises plan without skill progress; evidence edit/deletion arrives during inference. Each must map to actor/resource, BR and terms in later UC/diagram/design/test artifacts.

FR/NFR acceptance text remains pending synchronization at RP04–RP06. Historical rubric/model remain examples until new catalog/model work. RP07–RP08 complete use-case/activity/sequence/domain diagrams; RP09–RP15 complete architecture, data/API/inference/UI and verification/deployment design. This contract does not claim those artifacts finished.


## RP08 analysis projections

[Lifecycle/domain models](rp08-model-contracts.md) apply these approved rules to 35 draft views. D28 resumes analysis; D29 details and every model remain pending individual user review. This link does not amend BR01–BR16 or approve new behavior.
