# Nam's provider handoff for assessment and mapping

The current implementation is on `main` from `ce51345`. This guide supersedes the early
Gemini-only trial on the `khanh/assessment-contract-gemini` branch. Use the classes already
on main. Nam chooses the endpoint, model and thinking setting for the next trial.

## Check the wiring

[ModelConfig](../../backend/src/main/java/com/eterate/config/ModelConfig.java) reads
[application.yaml](../../backend/src/main/resources/application.yaml).
Check [DEC-17](../project/dec-review.md) when changing the demo decision.

| Runtime | Selection | Keys in the backend environment |
| --- | --- | --- |
| Offline | `INFERENCE_LIVE=false` selects FakeModel | None |
| Live primary | `INFERENCE_LIVE=true` selects ChatModel, `DeepSeek-V4.1-Flash`, high | `TOKENLAB_API_KEY` is required |
| Optional backup | [GeminiModel](../../backend/src/main/java/com/eterate/integration/GeminiModel.java), `gemini-helium`, medium | Add `GEMINI_API_KEY` alongside the primary key |

These values describe the checked-in defaults. The deployment can override them.
[ModelRunner](../../backend/src/main/java/com/eterate/job/ModelRunner.java) can start the backup on primary failure
or after 60 seconds. The first valid answer wins. An interrupted call may still consume quota.
Keep keys in a local process or deployment secrets. A shared backend profile affects every learner
on that host. Use a separate local database for provider selection tests.

## Reproduce the offline checks

From the repository root with Python and JDK 21, run the following in PowerShell.

```powershell
python evaluation/assessment/run.py --check
python evaluation/assessment/run.py --show --case A01
Push-Location backend
./mvnw.cmd "-Dtest=ChatModelTests,GeminiModelTests,ModelRunnerTests,ModelTransportTests,AnswerCheckerTests" test
Pop-Location
```

The scorer uses reference outputs. The adapter, transport, runner and citation tests exercise
simulated responses. Review how the checker resolves segment references, unsupported findings,
unknown IDs, opinion-only support and malformed responses. A valid source ID can still point to
a passage that fails to substantiate the explanation.

## Run one synthetic request

Check project access, quota, retention and the exact model ID first. Supply only the test key
for the provider being evaluated. The following commands consume external quota. Run the line
for the selected provider with synthetic cases only.

```powershell
# Primary, with TOKENLAB_API_KEY in the process environment
python evaluation/assessment/run.py --send --model DeepSeek-V4.1-Flash --level high --case A01 --per-minute 1
# Backup, with GEMINI_API_KEY in the process environment
python evaluation/assessment/run.py --send --model gemini-helium --level medium --case A01 --per-minute 1
```

Compare the result against [the synthetic conditions](../../evaluation/assessment/cases.json).
Check each claim against the cited passage. Repeat with an instruction-injection case from the
same file. Review the preliminary results before removing `--case A01` for the full suite.
Check the [scoring guide](../../evaluation/assessment/README.md) for reporting and quota behavior.
The Python runner calls each provider directly. Check worker behavior separately below.

## Verify the integration in the web app

1. Start a disposable local PostgreSQL instance and the API with the fake adapter. Use a verified
   learner and a published test criterion from [TestCriteria](../../backend/src/test/java/com/eterate/support/TestCriteria.java).
   The [browser smoke test](../../frontend/integration-notes.md) uses this deterministic fixture.
2. Start a new **local** API process with the approved keys and `INFERENCE_LIVE=true`.
   Check startup validation. Create a fresh synthetic goal, pin the published version as a target
   and add one practice item. Use the same input when comparing providers.
3. In Evidence, select the current revision and the target. Start an assessment, confirm the 202
   scope, poll to terminal state and open the matching history item. Inspect the saved
   `modelOrigin` for the actual model or list of contributors. The Home panel shows the latest
   result, including older simulated records. An assessment may legitimately have no gaps.
4. For a backup test, use a controlled local stub returning a retryable failure for the primary.
   Exercise timeout, cancellation, race completion and same-key replay. Check the run, job, final
   assessment, source citations and counters. The first successful completion should be unique.
   Avoid draining a live quota to induce failures.
5. Review [the worker rules](jobs.md) before changing retries or token accounting. Capture
   retries and interrupted calls in usage totals. Set a finite spending cap before paid traffic.
   Keep secrets, request bodies and raw evidence out of telemetry. The team must confirm
   retention and data handling before using any real student material.
6. Return the isolated process to `INFERENCE_LIVE=false` and check a fresh run reports
   `fake-adapter`. Existing results keep their recorded model identities.

## Decision to record

| Record | Trial result |
| --- | --- |
| Exact provider, model and level, instruction version and date | |
| Cases attempted, quota failures, median and p95 time, billable usage | |
| Conditions with false support, invented citations, critical failures | |
| Which attempts used backup, which answer was saved and why | |
| Decision, owner, rollback trigger and next review | |

Stop rollout on any critical false support. Repeat the same synthetic cases after changing the
instruction or model version. A model change requires the team's data and cost review.
