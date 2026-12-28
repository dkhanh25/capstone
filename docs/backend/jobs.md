---
type: "Playbook"
title: "Durable jobs and inference admission"
description: "PostgreSQL-backed jobs: admission, claim, lease, finalization, cancellation, deadline and lanes."
tags: ["backend"]
status: "draft"
generated: {"by": "claude-code/claude-opus-5-6", "at": "2026-12-22T07:06:52+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D32", "resource": "/docs/decisions/d32.md", "title": "Approved architecture"}, {"id": "D33", "resource": "/docs/decisions/d33.md", "title": "Approved data and API baseline"}, {"id": "D34", "resource": "/docs/decisions/d34.md", "title": "Approved inference design"}, {"id": "RP10", "resource": "/report/research/rp10-data-api.md", "title": "Data and API design"}]
---

# Durable jobs and inference admission

Jobs live in PostgreSQL and run inside the API process. Nam builds both the API side and the processing loop, a change from RP13 made on 2026-12-25.

A **run** is the business object the client sees. A **job** is an execution record and is never exposed. Runs move `pending → succeeded | failed | canceled`. Job states (`ready`, `claimed`, `done`, `dead`) are a proposal.

## Admission, one transaction

1. Load the goal by owner and check that every reference is readable. Anything else is `404`.
2. Claim the receipt; replay if it exists. A replay succeeds even when the scope has changed since.
3. For an assessment or mapping, check the size limits (5 evidence revisions, 20,000 characters in total, 6 criteria), then that the scope still fits: current goal and evidence revisions, evidence linked to this goal, `target` criteria. Reject with `422 invalid_scope` rather than trimming it. A plan run instead pins one focus in `run_focus`: the current priority, or a step that is not finished with its revision, and the minutes the step has to fit in.
4. Lock the owner's account row, then count unexpired pending runs. At the limit answer `429 admission_limited` with `Retry-After` up to the earliest deadline.
5. Insert run, scope rows and job with `deadline_at = created_at + 120s` and the origin correlation ID, and reserve budget with a conditional update on the period row so two requests cannot both take the last amount. No configured bound means no run: `409 budget_unavailable`. Return `202` and `Location`.

`InferenceRunServiceImpl`, `BudgetServiceImpl` and `JobServiceImpl` hold these steps. Limits live under `eterate.inference` in `application.yaml`. A run reserves its full `budget.per-run`; the period is a UTC calendar month. Both bounds are 0 while only the fake adapter exists, because it costs nothing.

## Claim, short transaction

```sql
update job set state = 'claimed', claim_generation = claim_generation + 1, attempts = attempts + 1,
       lease_until = least(cast(:lease as timestamptz), deadline_at)
where id = (
  select id from job
  where kind = :kind and deadline_at > :now
    and ((state = 'ready' and available_at <= :now) or (state = 'claimed' and lease_until <= :now))
  order by available_at, id
  for update skip locked limit 1)
returning id, claim_generation, deadline_at, origin_correlation_id
```

`JobRepository.findClaimable` does this with a `skip locked` read and an entity update in one transaction. Commit before calling the provider. Holding the row lock or a connection across a 60-second model call would drain the pool and slow ordinary requests.

## Process, no transaction

- `InferenceWorker` prepares the input in a short read, then makes one call per criterion. The calls of a run go out together on virtual threads; two runs may be processed at once.
- The claim lasts 30 seconds and is renewed every 10 while the call runs, never past the deadline. A crashed process therefore frees its job within 30 seconds.
- A run is an assessment, a mapping or a plan. `AssessmentStep`, `MappingStep` and `PlanningStep` each pair a protocol (instruction, message, schema, reading) with a checker; everything else is shared. A plan run makes one call.
- `LanguageModel` is the provider seam. An adapter honors the given timeout and throws `ModelException` with a run reason and whether a retry makes sense. `FakeModel` is the default and its text says it is simulated.
- `ModelCaller` retries a retryable failure up to 5 attempts, waiting about 2, 4, 8 and 16 seconds with jitter, and stops when the wait would cross the deadline. An invalid answer is asked again once.
- `AnswerChecker` turns segment refs into citations. It rejects unknown refs, more than four citations, links in the text and `supported` that cites only reported opinions.
- `MappingChecker` turns `first` and `last` into one passage. It drops `topic_only` and rejects unknown refs, ranges across two items, more than four passages per condition, repeated passages and links in the text.
- `StepChecker` accepts one step that fits the minutes, cites only published sources of the criterion and has no link in the text. Conflicting evidence only allows `clarify`. It cannot tell whether the text gives the answer away; the trials in `evaluation/planning` check that.
- An unexpected exception leaves the claim to expire, so another claim can try again.

### Cancellation and provider boundary

Each claim registers its criterion calls before rechecking its lease. After a successful cancellation commits, the local worker cancels every outstanding future for that run. A rejected lease renewal cancels only that generation. The worker releases its slot even if the adapter ignores interruption. The database finalization checks remain authoritative. Provider transports must honor interruption to stop the underlying request.

### Live models

`INFERENCE_LIVE=true` replaces the fake model. `ModelConfig` builds a primary `ChatModel` (DeepSeek V4.1 Flash on AMD Token Lab) and, when `GEMINI_API_KEY` is set, a backup `GeminiModel` (Helium). The application refuses to start live without `TOKENLAB_API_KEY`.

- `ModelRunner` asks the backup when the primary fails or has not answered after `backup-after` (60 seconds). The first valid answer wins and the other call is interrupted. The assessment records every model that contributed.
- `ModelProtocol` holds what both models share: the approved instruction, the message, the answer schema and reading the answer. Keep `check` before `finding` and `link` in the schemas, because models answer in that order. Tests keep the instructions equal to the `instruction.txt` of `evaluation/assessment`, `evaluation/mapping` and `evaluation/planning`.
- `HttpModel` limits requests in flight per model (`max-concurrent`). Token Lab refuses a fifth simultaneous request. Waiting counts toward the deadline.
- `ModelTransport` ends a call that has started answering but does not finish in time. Response bodies and keys never reach a log.
- Both providers are free tiers with no stated retention limit for submitted text, so use synthetic evidence only. The budget stays at zero because nothing is billed. Record cost per call before switching to a paid provider.

## Finalize, one transaction

```sql
update job set state = 'done', lease_until = null
where id = :id and state = 'claimed' and claim_generation = :generation
  and lease_until > :now and deadline_at > :now
```

`RunExecutionService` does this. Lock in the order job, run, goal, evidence everywhere. Zero rows means this attempt lost the right to write: discard the output. With one row, lock the run, confirm it is still `pending`, recheck owner and deletion markers, then call `AssessmentService.record`. It locks the goal and evidence and compares pinned inputs with current ones: matching inputs give a `current` result per criterion, changed but still readable inputs give `historical`. Save result, run state, pointer and accounting together. A mapping run stores its proposals through `MappingService.record` and works out whether they are current when they are read. The provider may be called more than once; the result is committed at most once.

## Rules

- **Deadline is truthful on read.** At or after `deadline_at`, a pending run reads as `failed/timed_out` even if no worker has recorded it. A periodic sweep persists it.
- **Cancel and finalize race on the job row.** Each updates it conditionally before touching the run, so the first commit wins and the loser changes nothing. Cancel sets the job to `dead`; canceling a terminal run only reads its state.
- **Retries** cover transient failures only, with backoff and jitter, inside the original deadline, attempt limit and reservation. Every attempt is accounted.
- **Reasons**: `timed_out`, `invalid_output`, `provider_refusal`, `provider_error`, `budget_exhausted`, `canceled_by_owner`.
- **Lanes**: two inference slots; export, purge and email each have their own limit. A slow model must not delay a purge.
- **Validation happens outside the model**: allow-listed references, exact excerpts, backend aggregation. Order: unresolved applicable conflict → `conflicting`; all required conditions supported → `supported`; some → `partial`; none → `insufficient`. A condition finding of `unmet` needs a citation and counts as not supported ([D39](../decisions/d39.md)).
- **Locators** are zero-based, half-open Unicode code point offsets on normalized text. Normalizing turns every line break into `\n` and applies Unicode NFC; each non-blank line is split into sentences, and each sentence is one segment (`Sentences`). Nam settled the offsets on 2026-12-25 and the sentences on 2026-12-28 ([RP19](../../report/research/rp19-mapping-instruction.md)). `method_version` rose to `assessment-v2` with that change. Java `String` indexes UTF-16 units: use `offsetByCodePoints` and `codePointCount`.
- **Mapping decisions.** Admission pins the chosen decisions, plus every unreviewed or rejected proposal for the same evidence and criteria (`run_mapping`). The model reads all evidence and is told only which links the owner removed; it never learns what was confirmed. `AnswerChecker` rejects an answer that cites a removed link. A later rejection, correction or changed decision makes the dependent results `stale`; confirming a link that was used provisionally does not.
- **Suggested steps.** `RunFocusService.describe` sends the chosen condition, what the review said, the cited passages, open steps and the feedback on the previous version of the same suggestion. It leaves out the full evidence and the criterion examples, because a sufficient example is an answer. With an outdated review it sends neither findings nor passages. `SuggestionService.record` locks the goal and adds a version; it never touches the plan ([RP20](../../report/research/rp20-next-step-instruction.md)).
- **Evidence is data.** Instructions inside it change nothing, and its links are never fetched.
- **Email**: recheck consent, schedule version and target just before handoff. An unclear outcome is `unknown`, reconciled before any resend. After sleep, skip expired reminders instead of sending a backlog.

## Waking the worker

Constant short polling keeps a serverless database awake and burns its free compute. In a single process, signal the local worker after the admission transaction commits. Admission publishes `JobQueued` inside the transaction, so listen with `@TransactionalEventListener`, whose default phase is after commit. Add a slower poll as the recovery path for restarts, retries and expired leases. `InferenceDispatcher` holds the listener, the 30-minute recovery poll and one timer set to the next expiring lease or waiting job. Under [D40](../decisions/d40.md) the host never sleeps and Neon Free allows 100 CU-hours a month, so run the recovery poll at most every 30 minutes and keep an in-memory timer for the next retry or due reminder. Measure the real usage.
