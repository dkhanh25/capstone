---
type: "Analysis Contract"
title: "RP08 lifecycle and conceptual-domain contracts"
description: "RP08 analysis models and traceable per-diagram review."
tags: ["RP08", "analysis-models"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T10:37:05+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D28", "resource": "/docs/decisions/d28.md", "title": "User resumes full RP08 analysis and per-diagram review"}, {"id": "RP07", "resource": "/report/research/rp07-use-cases.md", "title": "Approved use-case flows"}, {"id": "MODEL", "resource": "/report/diagrams/rp08/manifest.json", "title": "Editable analysis model"}]
---

# RP08 lifecycle and conceptual-domain contracts

**Report-ready model under D30; compiled-report review pending.** Approved [FR](../requirements/functional/index.md), [NFR](../requirements/quality/index.md), [BR](behavior-contracts.md) and [UC](use-case-contracts.md) remain authoritative. The [semantic manifest](../../report/diagrams/rp08/manifest.json) is the editable diagram source; [the Vietnamese worksheet](../../report/research/rp08-diagram-review.md) is the review entry. No implementation or architecture is inferred from the diagrams.

## Reading conventions

Activity actions use the [named vertical swimlane standard](../governance/activity-diagram-standard.md); responsibility is in the lane heading. explicit merge diamonds combine exclusive alternatives, not concurrent work. Filled initial nodes and bullseye activity finals bound each invocation. A call to another view identifies its continuation; it is not a mandatory include relation for every use case. Guards must be mutually exclusive; else means none of the prior guards applies.

Sequence views treat the application as one black box. A01/A02 and only the relevant A03/A04 appear outside it. Solid filled arrows are calls, open solid arrows are asynchronous handoffs, dashed open arrows are replies. Self-messages are application responsibilities, not invented components. An alt selects one operand; opt may be skipped; ref names exactly one separate interaction. A note can explain another view without turning it into a second ref target. Permission is checked before private content and again before commit/delivery/download.

State labels use `event [guard] / effect` where applicable. Composite Open in ST02 abbreviates transitions from any active action substate; it is not an extra business status. A returned event can be rejected without changing state when permission, current revision or a guard fails. Terminal inference states never return to pending under the same run identity. Absence of a final pseudostate on a reopenable object is deliberate.

Domain views use UML class boxes for business concepts, not ORM classes or tables. Multiplicity next to an end counts instances at that end for one instance at the opposite end: 1 exactly one; 0..1 optional one; 0..* zero or more; 1..* one or more. Plain association lines impose no navigability. Hollow triangles point to the general concept. Each feedback WorkVersionReference resolves exactly one ActionRevision XOR ActionProposal with the same owner. Published shared criteria cite at least one source; draft/personal criteria may have none. Content must be treated separately from a permitted historical identity marker after deletion.

## Cross-view invariants

1. Every private target, input revision, returned fragment, decision and derived view must share the authorized owner. A02 catalog authority never opens private work. Auth failure exits before data-bearing messages.
2. Each inference operation pins its own selected revisions, criterion versions and method/configuration references. Prior results do not become current just because the run succeeded. Context-only availability changes can revise a plan without invalidating unrelated skill interpretation.
3. Original mapping proposal and append-only owner decisions are separate. A correction stores its valid corrected criterion/version and supplied exact span references independently from the original proposal. Unreviewed remains provisional; rejected associations cannot count as confirmed support. Accepted/corrected input to a later assessment is pinned in that later operation's scope.
4. Criterion support (supported/partial/insufficient/conflicting) and snapshot currentness (current/stale/historical/redacted) are independent axes. Empty evidence may yield a valid insufficient result for a usable criterion; absent criterion coverage yields an explicit manual/coverage limitation, not a fabricated sourced assessment. Processing failure is a different outcome.
5. Manual plans and recorded off-platform results remain possible. A completed action requires a result note or permitted result reference; completion, clicks, streaks and email opens do not prove skill growth. Feedback names the exact owned suggestion/action version and cannot silently replace it.
6. Published content versions are immutable; revision creates a new draft identity/version. Retirement blocks new selection while preserving permitted history. Personal criteria remain owner-scoped and are not silently equivalent to published content.
7. Reminder email is opt-in and separate from in-app checkpoint state. Recheck target and latest schedule before handoff; no task debt after absence. Logical reminder identity survives bounded delivery attempts. Unknown is reconciled before resend. Submitted means provider handoff acknowledged, not inbox delivery; already-handed-off email cannot be recalled by changing preferences.
8. Confirmed deletion stops affected access/read/selection/reuse immediately, then active purge ≤24h and backup expiry ≤7 days. Mixed-source narratives and exports containing deleted content are blocked/redacted. Retained markers contain no deleted text, survive the recovery window and are replayed before restored access opens. Provider retention/deletion is a separately disclosed boundary.
9. Acknowledgement ≤2s and admitted inference deadline ≤120s include waiting/retry. These labels preserve the RP06 targets; drawing them does not demonstrate timing, cost, accuracy or usability compliance. Canceled/deleted/expired runs cannot promote late output. Manual saved work survives recoverable inference failure.

## Selected report details and review boundary

[D29](../decisions/d29.md) isolates Q1 action resume/reopen semantics, Q2 suppressed delivery representation, Q3 timeout as a failure reason and Q4 conceptual version/scope cardinalities. D30 delegates their selection for the report; no separate pre-report approval gate remains. They are selected report details under D30, not amended acceptance conditions.

## State/event/guard/effect register

The register below is generated from the same manifest as the pictures. Notes and initial arrows are included when they constrain interpretation; note associations are excluded from transition lists. An event without an explicit guard still requires owner authorization and valid target revision.

### ST01 — Goal: active, paused, closed

Goal lifecycle do owner quyết định, độc lập năng lực và thời gian vắng mặt.

Object entry precondition (not an initial-transition guard): create [valid goal] / lưu revision.

| From | Event / guard / effect | To |
| --- | --- | --- |
| initial | unconditional initial transition | active |
| active | pause / giữ history | paused |
| paused | resume [owner xác nhận context] | active |
| active | close / dừng theo đuổi | closed |
| paused | close / không task debt | closed |
| closed | reopen / khôi phục versions/work; recheck context | active |

Review: Closed không là final bất biến vì owner có thể reopen; paused/closed không được dispatch active reminder.

### ST02 — Action: lifecycle và result history

Composite Open gom bốn trạng thái chưa kết thúc; complete có note/ref, reopen giữ result cũ.

Object entry precondition (not an initial-transition guard): create [valid action].

| From | Event / guard / effect | To |
| --- | --- | --- |
| initial | unconditional initial transition | planned |
| planned | start | in_progress |
| in_progress | markBlocked / ghi obstacle | blocked |
| blocked | continue [owner chọn] | in_progress |
| planned | pause / remember planned | paused |
| in_progress | pause / remember in_progress | paused |
| blocked | pause / remember blocked | paused |
| paused | resume [previous=planned] | planned |
| paused | resume [previous=in_progress] | in_progress |
| paused | resume [previous=blocked] | blocked |
| in_progress | complete [note hoặc ref] / ghi result | completed |
| planned | skip / giữ lý do nếu có | skipped |
| completed | reopen / giữ result history | planned |
| skipped | reopen / giữ skip history | planned |

Review: Open chỉ là nhóm UML, không phải trạng thái UI thứ bảy. Cho complete trực tiếp khi công việc đã làm ngoài platform.

### ST03 — Inference run và terminal outcomes

Pending được bounded; terminal không quay lại pending trong cùng run identity.

Object entry precondition (not an initial-transition guard): admit [owner/quyền/budget/limits hợp lệ].

| From | Event / guard / effect | To |
| --- | --- | --- |
| initial | unconditional initial transition | pending |
| pending | retry [finite attempts, budget, deadline còn] / cùng operation | pending |
| pending | valid output [trước deadline; còn phép] / lưu có kiểm tra deps | succeeded |
| pending | provider/invalid output/deadline / reason đúng | failed |
| pending | owner cancel/xóa/mất quyền / không dùng body muộn | canceled |

Review: Timeout là failed(reason=timed_out); succeeded vẫn có thể tạo output non-current nếu còn phép.

### ST04 — Latest owner decision trên mapping proposal

State ở đây là latest decision view, không sửa origin của proposal hoặc xóa decision revisions trước.

Object entry precondition (not an initial-transition guard): valid proposal / giữ method origin.

| From | Event / guard / effect | To |
| --- | --- | --- |
| initial | unconditional initial transition | unreviewed / provisional |
| unreviewed / provisional | submitDecision [owner/refs valid] | Decision choice |
| confirmed | submitDecision [owner/refs valid] | Decision choice |
| corrected | submitDecision [owner/refs valid] | Decision choice |
| rejected | submitDecision [owner/refs valid] | Decision choice |
| Decision choice | [choice=confirm] / append decision | confirmed |
| Decision choice | [choice=correct] / append corrected refs | corrected |
| Decision choice | [choice=reject] / exclude from basis | rejected |

Review: Unreviewed vẫn provisional; rejected không support assessment; correction phải có refs hợp lệ.

### ST05 — Currentness của snapshot, riêng với support

Đây là currentness, không phải mức thành thạo hoặc confidence.

Object entry precondition (not an initial-transition guard): commit [valid pinned inputs vẫn đúng]; commit [chỉ còn historical, vẫn được phép].

| From | Event / guard / effect | To |
| --- | --- | --- |
| initial | unconditional initial transition | Currentness khi tạo? |
| Currentness khi tạo? | [pinned inputs current và còn phép] | current |
| Currentness khi tạo? | [else: chỉ historical và còn phép] | historical |
| current | relevant input/mapping/criterion/method đổi | stale |
| current | new current snapshot / giữ original time | historical |
| stale | replaced/retained for permitted comparison | historical |
| current | delete dependent private content | redacted |
| stale | delete dependent private content | redacted |
| historical | delete dependent private content | redacted |

Review: Không stale→current bằng timer; reassessment tạo snapshot mới, redaction không được đảo ngược.

### ST06 — Catalog version: review, publish, retire

Published version immutable; content review là điều kiện publish, không đồng nghĩa expert validation.

Object entry precondition (not an initial-transition guard): create version [A02 được phép].

| From | Event / guard / effect | To |
| --- | --- | --- |
| initial | unconditional initial transition | draft |
| draft | edit/review/publish failed / giữ draft + lỗi | draft |
| draft | publish [ID/conditions/source/rationale/review valid] | published |
| published | request revision / tạo draft(v+1) khác | published |
| published | retire [A02 được phép] / block new selection | retired |

Review: Không có published(v)→draft(v); requested revision tạo object version khác.

### ST07 — Reminder preference và eligibility

Preference lifecycle khác target lifecycle và khác email opt-in.

Object entry precondition (not an initial-transition guard): owner tạo checkpoint / email off.

| From | Event / guard / effect | To |
| --- | --- | --- |
| initial | unconditional initial transition | enabled checkpoint |
| enabled checkpoint | snooze/reschedule / replace pending schedule | enabled checkpoint |
| enabled checkpoint | pause / suppress chưa handoff | paused preference |
| paused preference | resume [owner xác nhận lịch] | enabled checkpoint |
| enabled checkpoint | disable / suppress chưa handoff | disabled preference |
| paused preference | disable | disabled preference |
| disabled preference | enable [owner chọn lịch mới] | enabled checkpoint |

Review: Email default off; paused/closed/deleted target luôn qua dispatch guard, không auto re-enable do login.

### ST08 — Logical reminder delivery và ambiguous outcome

Trạng thái aggregate của một logical occurrence, giữ attempt history.

Object entry precondition (not an initial-transition guard): due occurrence / logical identity.

| From | Event / guard / effect | To |
| --- | --- | --- |
| initial | unconditional initial transition | pending |
| pending | preflight [không eligible] / không gửi | suppressed (pre-handoff) |
| pending | handoff [provider xác nhận nhận] | submitted |
| pending | handoff [biết chắc chưa nhận] | failed |
| pending | handoff [không rõ đã nhận] | unknown |
| failed | retry [safe, eligible, bounded] / cùng logical id | pending |
| unknown | reconcile [đã nhận] / giữ attempt refs | submitted |
| unknown | reconcile [chưa nhận] / mới đủ điều kiện retry | failed |

Review: Unknown không auto resend; submitted không là inbox delivery; opt-out sau handoff không recall.

### ST09 — Local content deletion và retained markers

Ngừng exposure trước cleanup và restore luôn áp lại marker.

Object entry precondition (not an initial-transition guard): commit input [đúng owner].

| From | Event / guard / effect | To |
| --- | --- | --- |
| initial | unconditional initial transition | available retained content |
| available retained content | delete [owner confirm] / stop read,reuse,affected export | access_stopped / processing |
| access_stopped / processing | cleanup lỗi / report, retry; vẫn access-stopped | access_stopped / processing |
| access_stopped / processing | purge active ≤24h / redact mixed narratives | active_content_purged |
| active_content_purged | governed backups hết hạn ≤7 ngày; còn marker chống resurrect | local_marker_only |

Review: Local purge không được gọi là provider erasure; lỗi cleanup không quay lại available.

## Domain review obligations

DM01 separates selected criterion versions and goal revisions from the shared/personal content authority. Published shared versions require source and actual review even if abstract multiplicities also permit incomplete drafts. DM02 distinguishes evidence identity/revision/span, per-operation input scope, inference execution, proposal, owner decision and criterion interpretation. DM03 represents plan/action changes, many review records informing a plan, task results and usefulness feedback to a specific work version. DM04 connects checkpoint target/preference, one logical delivery with physical attempts, protected export and the deletion/backup boundary.

These four overlapping projections share concept identity; repeated Goal/Owner labels are not four copies of an object. Derived narrative is subject to its input provenance and deletion policy even when a drawn association abbreviates the dependency graph. Physical schema, transactional isolation, database indexes, API enums, provider adapter and restoration mechanism belong to RP09–RP15.


## Activity presentation clarification under D30

Responsibility follows the named lane. AD06 checks whether a plan change needs saving in the platform lane; AD09 checks saved email consent in the platform lane, rather than prompting the user at dispatch time. AD09 explicitly separates the existing A04 receive/status behavior from the platform handoff (UC08a-M04/M05/E02); this extracts already specified behavior, adds no FR or acceptance target. The updated source retains every UC/AC mapping.
