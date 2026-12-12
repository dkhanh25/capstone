---
type: "Architecture Proposal"
title: "Grounded inference and reusable evidence inputs"
description: "Provider-neutral technical slice and evaluation plan."
tags: ["requirements"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-06T08:51:26Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D14", "resource": "/docs/decisions/d14.md", "title": "Complete report and incremental execution, 2026-12-06"}, {"id": "B11", "resource": "/docs/requirements/baseline-v1-1.md", "title": "Scope refinement and design rationale"}]
---

# Grounded inference and reusable evidence inputs

Candidate inference design preserved from [the historical prototype slice](../requirements/baseline-v1-1.md). Reconsider it within the full requirements/design review under [D14](../decisions/d14.md) and [RP09–RP14](../../report/execution-plan.md); no model is trained, fine-tuned, published or registered. Begin with a module and one existing model endpoint. A worker, sidecar or separate serving component is a later choice if measured blocking or isolation warrants it.

1. Authorize the request, then load only selected evidence revisions and the versioned demo rubric. Normalize text with a defined span coordinate convention, keep a mapping to the displayed source, and assign stable segment IDs. Compute cheap reusable inputs such as segment/token counts (tokenizer version recorded where applicable) and candidate criterion hints; hints are not skill labels.
2. Store reusable input projections keyed by owner, evidence ID, revision and extraction/schema version; include rubric/retrieval version for rubric-dependent fields and encoder version if embeddings are tried. Re-read ownership/current revision before reuse. Missing or stale projections are recomputed; removed input is not reusable. Raw evidence and accepted assessments remain separate. A provider-neutral projection can initially live with application data. This is a narrow serving-side feature layer inspired by [Feast's serving patterns](https://docs.feast.dev/master/getting-started/architecture/model-inference), not a full Feature Store or a prediction cache.
3. Build a bounded request with criterion IDs and source segments. Adapter returns structured proposals: criterion ID, source segment ID, exact quote, support status and short rationale. Validate schema, ownership/revision, IDs and quote match outside the model. Reject invalid items; if none are usable, show failed or insufficient as appropriate, never invent a result. Refusal/timeouts leave input intact. Recheck revision before promoting a result; log run ID, model/configuration, stage duration, usage if returned, validation outcome and cache hit/miss without raw evidence in logs.
4. Show suggestions for review, record human edits separately, and generate one editable next action. Compare assessments under matching rubric/method; record differing method as reinterpretation. A stale run may not overwrite a current result.

The inference run pins the selected revision IDs, rubric, request template, schema and model configuration. A span is valid only if its quote resolves unambiguously to the pinned segment; otherwise reject it rather than guess a location. A valid assessment with no supporting evidence returns insufficient; a failed request or all-invalid response returns an inference error. Structural validity alone does not establish that a quote supports a criterion; use labeled examples to evaluate semantic correctness.

## Experiments

- **Quality:** compare full demo rubric context (baseline) and shortlisted rubric context using the same model/configuration and labeled inputs. Keep a full-rubric fallback when shortlisting produces no useful candidates; log it. Count missed criteria, unsupported spans, abstention on insufficient evidence, token usage and latency. Keep tuning examples separate; include clear support, irrelevant input, partial or conflicting evidence, and misleading technology mentions. Report precision/recall with sample sizes and error examples. A shorter prompt is not evidence of better matching.
- **Reuse:** under the same context strategy and fixed revisions, compare recomputation against warm projection reuse. Measure preparation time separately from model-call time and verify identical prepared input. Test misses after revisions, rubric-dependent version changes and deletion; cross-owner access must fail. No presumed gain. Retain the simpler path if gains are negligible or shortlisting loses too much coverage.
- **Reliability:** use a fixture adapter for malformed JSON, fabricated spans, unknown IDs, refusal, timeout and late output. A live run is needed before making claims about model quality, token usage or serving latency.

The first spike is one API evidence excerpt → reviewed criterion mapping → additional validation-test evidence → reassessment, with a trace showing which data and model configuration produced each result.
