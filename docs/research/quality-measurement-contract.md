---
type: "Measurement Contract"
title: "Quality measurement conditions and verification plan"
description: "RP06 reference workloads, metric definitions, target rationale and evidence obligations."
tags: ["requirements", "RP06"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:37:02Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D23", "resource": "/docs/decisions/d23.md", "title": "RP05 approved"}, {"id": "NFR", "resource": "/docs/requirements/quality/index.md", "title": "Current proposed quality records"}, {"id": "EVIDENCE", "resource": "/docs/references/rp06-quality-evidence.md", "title": "External source locators"}]
---

# Quality measurement conditions and verification plan

**Approved baseline under [D25](../decisions/d25.md); no benchmarks, users, annotations or runtime checks have been executed.** These are full-product specification conditions, not a small report version, commercial SLA, measured demand, user subscription quota or authority to spend money. [D24](../decisions/d24.md) records reviewed choices/alternatives, accepted under D25. Historical numeric assumptions are replaced, not silently inherited.

## 1. Evidence types

- **Invariant:** every applicable case in a declared security/currentness/reference matrix must satisfy the rule. “Zero failures” refers to that matrix; it cannot prove absence of every unknown vulnerability.
- **Engineering objective:** project-selected value under a declared workload/environment, pending implementation measurement and user review. Sources justify how to measure, not the exact value.
- **Empirical claim:** can be made only after collecting actual results, retaining counts/limits and linking to the tested build/configuration. No such results exist in this milestone.

## 2. Reference profiles

| ID | Proposed conditions | Meaning and limit |
| --- | --- | --- |
| W1: saved-data interaction | Synthetic dataset: 100 owners; each 10 independent goals, 200 text evidence revisions (average 2,000 Unicode characters), 500 retained derived/action/review records. Twenty concurrently active authenticated clients each issue four valid ordinary operations per minute, total 80/minute, for a measured 30-minute window after separately reported warm-up. Mix: 50% saved-record reads, 30% evidence/goal/action writes, 20% review/reminder controls; use at least 20 requests per separately scored operation class. | A modest explicit engineering envelope for accumulating personal history; no research claim of 100 customers, no account/catalog cap. Fixture generation must document ownership, relationships and field sizes. Export and inference completion have separate timing. Model-outage tests reuse W1. |
| W2: inference | Two admitted inference operations overlap; repeat at least 30 admitted runs across mapping, assessment/gap and plan/re-entry tasks, with at least 10 per category. Each uses one selected goal, up to five supplied excerpts totalling 20,000 Unicode characters, up to six fully specified criterion versions and ten relevant recent action/review entries. Record actual serialized input/token counts. Provider operational, rate configuration and network declared. | Profile only, not input truncation policy or a claim that 20,000 characters equals a token limit. Keep the other W1 interaction load running during W2 to check isolation. Normal-provider completion and injected-outage recovery are scored separately. |
| WL: lifecycle | A W1-size owner snapshot for export; the full W1 dataset for backup/restore, plus deletion markers, mixed-input narratives, pending work and at least two owners checked after restoration. | Recovery measures apply to that size/configuration. Larger production capacity needs its own measurement. |
| QE: AI semantics | At least three fully specified and content-reviewed criterion versions, including the worked SWE-TST-02 example; at least 96 held-out evidence/goal/criterion cases, with at least eight adjudicated cases in each of four support states per criterion. Mapping opportunities include at least eight relevant and eight irrelevant examples for each criterion. At least 20 held-out planning/re-entry cases can share the evidence pool. | These are proposed minimum coverage conditions to expose per-state failures, not a statistically representative SWE benchmark. Only one criterion is fully drafted today; further content review and reviewers remain prerequisites. Twenty-three other candidate tasks are not silently treated as ready. |

Record hardware/hosting allocation, build, dataset seed/manifest, client/browser versions, network conditions, warm-up, test interval, timezone, provider/model/config and exact operation classes. Record deployment limitations; do not silently run a smaller profile and claim W1/W2 compliance. If a task/model cannot fit the declared envelope, report a failure/limit and propose a reviewed change. Mixed-language/SWE-goal variation should be represented; do not extrapolate to untested languages or all SWE domains.

## 3. Timing and completion definitions

Ordinary latency: client submission to complete usable response for a valid request. Report successful-response p50/p95 per operation class plus total requests, successes, errors/timeouts and offered/achieved throughput; target p95 ≤2 seconds and success ≥99%. Accidental failures stay in the denominator. Deliberately invalid/unauthorized fixtures are separately identified, not silently counted as normal success. Report server timing separately if useful; it cannot replace end-to-end time. Percentiles use the sorted nearest-rank value (ceil(p*n)), with sample size stated; aggregate percentiles are not averaged across classes.

Inference acknowledgement: submission to visible accepted/pending or explicit rejected status, target ≤2 seconds. Accepted-run deadline: submission to terminal result/failure/cancel state, ≤120 seconds including admission/wait/attempts/validation. A client connected under the declared test conditions observes that state; offline clients must receive the correct state on resumption, not an impossible live-delivery promise. Normal-provider W2 useful completion target ≥90% of admitted runs by deadline; invalid output/failure/timeout is not a useful completion. A valid insufficient result may count, but NFR09 prevents blanket abstention being mistaken for semantic quality. Report rejections separately and do not satisfy completion targets by refusing all normal W2 requests.

For reminder scheduling, due time is owner-local time with explicit timezone and stored instant/ambiguity resolution; detailed DST behavior is designed at RP07/RP10. Measure provider handoff, not email inbox receipt. A due in-app checkpoint is correct on the next successful read. Under operational W1 conditions, eligible email handoff ≤5 minutes after due; owner opt-out/schedule changes before handoff suppress old work. Outage catch-up follows current user-controlled scheduling, without duplicate delivered reminder debt.

## 4. Cost and overload definitions

Before a paid configuration is enabled, an authorized operator sets finite request/attempt/output limits, per-run bound B_run and period bound B_period, currency, period boundary/timezone and price/configuration version. Values follow actual provider terms and team budget at RP13; this is deliberately a parameterized deployment requirement rather than an invented USD ceiling. With no configured bound, paid starts are disabled. No user quota or reminder cadence is introduced here.

Admission conservatively reserves the maximum declared billable exposure of all attempts within B_run and remaining B_period; concurrent starts share that accounting boundary. Unknown/uncertain charge remains reserved until reconciled, not treated as zero. If upper-bound pricing cannot be justified, that configuration cannot claim a hard bound and remains disabled for paid use. Provider cancellation/timeouts can still incur charges. Record estimates versus provider actuals and explain discrepancies; hosting/delivery are separate cost lines. Proposed deterministic test uses accounting units, e.g. period 10, run bound 3 and remaining 5: two parallel 3-unit reservations cannot both be admitted. This is a synthetic boundary test, not actual pricing or payment authorization.

Overload/oversize/budget rejection preserves saved input, gives a clear reason and permits manual work; no hidden truncation or unbounded retry loop. Exact admission strategy, queue/cache choice and finite attempt counts belong to design, but must satisfy the same bounded response and no duplicate commit contracts.

## 5. Lifecycle objectives and rationale

| Objective | Proposed value | Reason and boundary |
| --- | --- | --- |
| Export generation | ≤120 seconds for valid WL owner snapshot in normal operation | Complete portable history can be slower than a normal read; an always-failing export is not compliant. Error conditions are tested separately. Format/schema is documented in design, not forced to a vendor. |
| Export artifact expiry / active purge | ≤24 hours | Limit incidental exposure of transient exports and bound asynchronous cleanup, while application access stops at deletion acknowledgement. Not a statutory deadline. |
| Backup retention | ≤7 days | A short recovery horizon limits deleted-content persistence for a reflective planning application; actual backup/provider capabilities must be checked. Deletion markers outlive the backups they govern and are replayed before reopening. |
| Disaster RPO | ≤24 hours | Explicitly accept at most one day of potential data loss after a disaster rather than introduce transactional zero-loss infrastructure. Report failed/missing recoverable points. Ordinary acknowledged writes still must not vanish during normal races (NFR04). |
| Disaster RTO | ≤4 hours from declared interruption | A proposed half-day recovery tolerance for a non-emergency planning application; not a high-availability promise. Includes recovery checks/deletion replay before opening service. |

These trade-offs are provisional product/engineering judgements needing review, not facts about user tolerance. A timed restore drill and data-loss comparison are required before claiming achieved RPO/RTO. No 99.9% monthly SLA or external provider-erasure promise is made. Provider retention and team budget are explicit deployment decisions, not resolved by citing a general framework.

## 6. AI evaluation definitions

Freeze criterion conditions/versions and annotation instructions first. Seek two independent readings of mapping relevance and required-condition support, record reviewer background and initial disagreement, and adjudicate with a written reason. No individuals are assigned or claimed to have reviewed. Report unresolved cases and reasons; do not silently delete difficult examples. Metrics need the declared minimum adjudicated coverage in QE; unmet coverage means not verified. Critical cases include no evidence, contradiction, unreported team contribution, tutorial attribution, method-only/context changes, private criteria outside catalog, injected instructions and false skill-certification language.

Mapping unit: an evidence/goal pair over the frozen candidate criterion set, fully annotated for relevant/non-relevant candidates. TP/FP/FN use initial model selections **before owner correction**; abstention yields FN for relevant unselected criteria. Precision=TP/(TP+FP), recall=TP/(TP+FN), micro summed over opportunities; target ≥0.85/≥0.70. Report per-criterion counts, excluded/unresolved opportunities and coverage. No-positive-prediction precision is undefined, not 1.

Invalid/error outputs are retained in the evaluated sample: absent mappings produce FN for relevant targets, and missing/invalid support predictions are shown in an additional abstention/error column and count as FN for the expected state. Do not drop failed runs from semantic denominators; report rejection/errors separately.

Support unit: one pinned evidence/context/criterion case, annotated against its required conditions into supported/partial/insufficient/conflicting. Report a four-state confusion matrix, precision/recall/F1 per state and unweighted macro-F1, target ≥0.75. Missing expected-state predictions incur FN; a missing metric denominator is disclosed, never silently dropped. QE requires every state per criterion. Critical-rule fixtures require zero accepted misleading claims in that finite suite; this does not guarantee a stochastic model never fails outside it.

Planning/re-entry unit: one supplied context and proposed next step, scored blind to its source if practical using five binary checks: target/context match; evidence/goal-grounded rationale; limitations/uncertainty; feasible scope; observable next output. Pass only if all five pass; target ≥16/20. Clarification or goal review may be better than a study assignment. Report per-check failures and disagreements, not only an aggregate preference.

Keep development/RP05 calibration examples and near-duplicates out of held-out evaluation; record synthetic versus authorized/anonymized-real inputs separately. The proposed 96/20 sizes support initial fault discovery, not population accuracy confidence. If development uses evaluation failures, that set becomes diagnostic; new held-out data is required for a fresh generalization claim. At RP14 compare an appropriately controlled plain-prompt baseline using the same permitted information/model/budget where feasible; otherwise clearly report the comparison not run, without claiming superiority. Report semantic quality together with cost, latency, coverage and false-support cases; a quality improvement from changing the model is not user skill growth.

## 7. Verification coverage and close-out evidence

- **VQ01 → NFR01 → FR01/04/05/06/11/12/13/15:** enumerate protected operations and actors; tamper identifiers, expired/revoked links, direct derived-data access and injection instructions; inspect transport/storage settings, logs, emails and provider-boundary disclosure. No penetration test has been run.
- **VQ02 → NFR02 → FR03/05/06/07/08/09/10/11/12/15:** audit every fixture result for applicable fields, resolvable authorized locators and readable provenance/currentness; include manual, mixed-source, redacted and unknown-reference cases. Auditability is not bitwise reproducibility.
- **VQ03 → NFR03 → FR01/04/05/06/08/09/13/16:** deterministic timeout/network/invalid-output faults; model outage plus W1 actions; duplicate/cancel/edit/delete/late races; virtual-clock timezone, opt-out-before-handoff, delivery rejection/unknown and outage-resume cases. Normal useful-completion rate is separately constrained by NFR06.
- **VQ04 → NFR04 → FR02/04/05/06/07/08/09/12/15/16:** enumerate change→affected/unaffected artifacts, then test reordered acknowledgements/completions and restore. Inspect revision identity, currentness and retained comparison explanation; no specific storage architecture is selected.
- **VQ05 → NFR05 → FR01–FR13/FR15/FR16:** keyboard/reflow/error-state inspection for owner and catalog controls; record browser/device/version and authorized task study with assistance, completion/time and answer scoring. Report individual failures and limits; do not recruit or claim consent/results in this document.
- **VQ06 → NFR06 → FR01–FR13/FR15/FR16:** benchmark each operation class under W1; repeated live W2 when configuration is available; report environment/distributions/errors. Use deterministic accounting fixtures for exact-budget, parallel reservations, retry, unknown rate and overload boundaries. Live provider cost bounds must be justified before enabling paid requests.
- **VQ07 → NFR07 → FR01/04/06/09/11/12/13/16:** complete export and owner-only download; deletion races, mixed narratives and derived reuse; clocked purge/expiry; age-bound backup and timed restore with deletion replay. This document specifies a drill, not a completed backup/restore result.
- **VQ08 → NFR08 → FR02/03/05/06/08/09/12/15:** substitution and catalog-version change exercises with fixed business cases; inspect responsibility/traceability records and execute a clean-environment reproduction when implementation exists. No maintainability result is claimed now.
- **VQ09 → NFR09 → FR03/05/06/07/08/09/10/12/16:** reference-validation negatives, scored frozen mapping/support cases, blind planning/re-entry judgements and critical misleading-claim fixtures. Report counts/denominators and uncertainty; no actual dataset, reviewers, model run or score is claimed by writing these targets.


Every final test record needs NFR/AC ID, stimulus/data manifest, expected response/measure, actual observation, configuration/build/time, pass/fail/unknown and retained evidence. Passing document consistency checks is not passing these VQ groups. RP07–RP08 elaborate actor/behavior diagrams; RP09–RP13 resolve component/data/provider/deployment decisions; RP14 builds actual test cases and evaluates; RP15 executes recovery/deployment evidence. If measurements show a target infeasible, the user permits evidence-based relaxation under D25: preserve original/revised conditions, failure and rationale rather than weaken it silently.
