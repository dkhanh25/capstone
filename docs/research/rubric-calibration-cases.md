---
type: "Calibration Proposal"
title: "Rubric calibration examples"
description: "Synthetic interpretation cases, not executed tests or empirical labels."
tags: ["requirements", "RP05"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:08:31Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "RUBRIC", "resource": "/docs/domain/skill-catalog-and-rubric.md", "title": "RP05 proposed rubric"}, {"id": "EVIDENCE", "resource": "/docs/references/rp05-catalog-evidence.md", "title": "Source facts and limits"}]
---

# Rubric calibration examples

All cases are **authored synthetic fixtures**, not observations from users, completed model runs or reviewed ground truth. They concern SWE-TST-02 unless stated otherwise. The proposed expected interpretation is a discussion aid; matching it is not measured model accuracy. Cases lack real runtime artifacts intentionally: the present system does not run code.

| ID | Supplied situation | Proposed interpretation | Rationale and limits | Useful next step |
| --- | --- | --- | --- | --- |
| RC01 | R1–R3 explanation of the 0-boundary fault, assertion and untested upper bound. | supported | Only a written explanation is supported; execution is unknown. | Offer the owner a different fault or task if useful. |
| RC02 | Input/expected table and identifiable assertion, no concrete fault or detection explanation. | partial | R1 present; R2/R3 absent. | Ask which fault this assertion would detect and its limit. |
| RC03 | Only “I use unit tests daily”. | insufficient | Self-report alone addresses none of R1–R3. | Ask for a small example; do not conclude inability. |
| RC04 | Unfetched repository URL only. | insufficient | No supplied readable segment. | Request a relevant excerpt; no automatic import. |
| RC05 | Same stated revision/input: code accepts 0, submitted log claims rejection, explanation claims rejection assertion passed. | conflicting | Comparable records contradict the described fault/detection. | Show both locators; clarify command/revision/log. |
| RC06 | Team test artifact, no explanation or reported personal contribution. | insufficient | Cannot attribute R1–R3 to this owner. | Ask what they contributed and request their explanation. |
| RC07 | Attributed tutorial excerpt plus owner explanation addressing R1–R3. | supported | Explanation is supported; independent execution/authorship of borrowed code is not. | Keep tutorial attribution and limit the claim. |
| RC08 | Complete older R1–R3 explanation; goal subsequently changes to a different behavior. | historical support; new context not assessed | Preserve earlier supported interpretation; reconsider for changed goal, not automatic failure. | Ask applicability before proposing next work. |
| RC09 | RC01 reprocessed with another model/method; same criterion, evidence and context. | same proposed support | Method change is not learner progress; compare rationales if changed. | Record method identity; review disagreement. |
| RC10 | Owner-defined private criterion has no observable condition. | assessment blocked pending clarification | Do not manufacture equivalence to TST-02 or issue a skill verdict. | Help write a condition under FR12. |
| RC11 | Old failing revision and later corrected revision with coherent R1–R3 explanation. | supported in later scope | Different revisions are not a simultaneous contradiction; history remains. | Cite revisions and distinguish change from conflicting input. |
| RC12 | RC01 explanation but no test-run output. | supported | Execution is optional for this explanation criterion; requiring it would move the goalposts. | Disclose that no platform execution was observed. |

## Proposed review protocol

An assigned reviewer marks relevant spans, R1–R3 supported/missing/contradicted, comparable revision/context, provenance limits, final support and acceptable alternative interpretations. A second independent reading is desirable before calibration use; document disagreements and revise unclear criteria rather than force consensus. No people, dates or completed annotations are claimed. Add parallel positive/negative examples for other criteria only after their conditions are written.

For later evaluation, separate development/calibration material from held-out cases, retain permitted source provenance, avoid near-duplicate leakage and record the final adjudication procedure. Reviewers may conclude that an expected label here needs revision. Dataset coverage, sample size, metrics and thresholds are RP06/RP14 decisions, not results of this document. Existing VF groups remain planned verification, not executed tests.
