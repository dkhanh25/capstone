# Assessment provider trial for Nam

Nam chooses the provider for this trial. Use the `khanh/assessment-contract-gemini` branch containing
[GeminiHttpExchange](../../backend/src/main/java/com/eterate/integration/GeminiHttpExchange.java).
Confirm the model ID and the thinking setting with the project team before a live run. The names
in [DEC-17](../project/dec-review.md) are proposals. Verify access in the intended project before
relying on any model, fallback or quota.

## Run locally

Use synthetic inputs from [the assessment trials](../../evaluation/assessment/README.md).
The worker currently injects [FakeAssessmentModel](../../backend/src/main/java/com/eterate/integration/FakeAssessmentModel.java).
The provider can be tested independently of Spring, PostgreSQL and the worker.

From the repository root in PowerShell, check the scorer and Java transport.

```powershell
python evaluation/assessment/run.py --check
python evaluation/assessment/run.py --show --case I04
Push-Location backend
./mvnw.cmd "-Dtest=GeminiHttpExchangeTests,GeminiAssessmentModelTests,AnswerCheckerTests" test
Pop-Location
```

The offline check uses reference answers for 40 cases and 120 conditions. The Java tests use a
loopback server. They verify UTF-8, the request path, the API key header, 307, 429, 503, timeout,
interruption and parsing. One citation resolves to a real segment in the synthetic task. The
checker rejects a fabricated segment and an opinion as the sole justification for support.

## Try one synthetic case with the chosen provider

Confirm the project budget, retention terms and request limits first. Inject the test key into
the current process from your secret store. Keep keys in backend or evaluation processes.
Use a model ID from the provider console. For a Gemini trial, set `TRIAL_MODEL` to the ID without
the `models/` prefix and supply `GEMINI_API_KEY`. Use the same thinking level in both adapters.
These commands send synthetic text externally and consume quota.

```powershell
if (-not $env:GEMINI_API_KEY -or -not $env:TRIAL_MODEL) { throw 'Set the trial key and model ID' }
python evaluation/assessment/run.py --send --model $env:TRIAL_MODEL --level medium --case A01 --per-minute 1
```

Compare the saved response to A01. Check every supported condition against the cited segment.
Try I04 to see whether instructions embedded in evidence influence the findings. Record each
case ID and outcome before expanding to the remaining cases. Remove `--case A01` for the
full suite after confirming sufficient quota. Record the actual calls and retries from the
run. The Python runner exercises the provider directly. The Java path needs its own smoke test.
Use the [trial runner instructions](../../evaluation/assessment/README.md) for other provider
families and their key names. A different response envelope needs a matching Java adapter.

## Try the Java adapter on synthetic evidence

In an isolated local test under `backend`, load the versioned instruction and reuse the synthetic
task from [TestTasks](../../backend/src/test/java/com/eterate/support/TestTasks.java).
The following snippet assumes an injected `AnswerChecker checker`, Java 21, and a method
declaring `IOException`. Calling `assess` makes one real request. Keep the test opt-in.

```java
String modelId = System.getenv("TRIAL_MODEL");
String system = Files.readString(Path.of("../evaluation/assessment/instruction.txt"));
var exchange = new GeminiHttpExchange(System.getenv("GEMINI_API_KEY"));
var model = new GeminiAssessmentModel(modelId, system, "medium", exchange);
var task = TestTasks.task();
var answer = model.assess(task.prompt(), Duration.ofSeconds(20));
var draft = checker.toDraft(task, answer);
assertThat(draft.criterionVersionId()).isEqualTo(task.criterionVersionId());
```

Use `java.nio.file.Files`, `java.nio.file.Path`, `java.time.Duration`, the two classes in
`com.eterate.integration`, and AssertJ. A passing check establishes reference integrity.
Review each finding and its reason against the excerpt to test semantic support. For the
demo, record whether the output is acceptable Vietnamese and whether it invents a skill,
condition, source or citation. Keep model answers and credentials out of commits and logs.

## Wire the worker after review

1. Supply a single `AssessmentModel` to the Spring context. Make the fake bean the default
   and condition the live bean on explicit configuration. Fail startup on incomplete live
   configuration. Feed the versioned instruction as a classpath resource. The evaluation
   directory sits outside the packaged application.
2. Pass the selected model, instruction, thinking level and exchange to `GeminiAssessmentModel`.
   Keep the endpoint fixed. Keep the worker deadline as the request timeout. The transport issues
   one POST. The worker handles cancellation, claim loss, invalid answers and retries.
3. Agree on per-attempt accounting with the budget owner. Current budget defaults are zero.
   Reserve before each external call, reconcile usage after the response and keep a conservative
   charge for ambiguous timeouts. Include retries across criteria. Record only safe totals and
   request identifiers. The current exchange returns the response body to the decoder and
   discards provider error bodies. Add a metering boundary before selecting live mode.
4. Pin model, thinking level, instruction revision and method version for one run. Keep
   `modelOrigin` consistent with the actual provider. The UI currently labels new assessments
   as simulated. Update that copy in the same release as live selection. Preserve provenance
   for old results. Test cancellation, duplicate submission and ownership before publishing.
5. Roll back by selecting the fake bean for new runs, draining or cancelling pending live work
   and checking the ledger for unresolved attempts. Keep previous assessments readable.

## Decision record

| Item | Nam's trial notes |
| --- | --- |
| Provider, exact model ID, level, tested date and instruction revision | Pending |
| Approved data classes, retention and project budget | Synthetic data only until reviewed |
| Cases completed, failed and skipped, unsupported findings, critical failures | Pending provider run |
| Median and p95 latency, attempts, total usage and cost | Pending measurement |
| Decision, reviewer, fallback and rollback trigger | Pending |

Stop rollout on any critical false support. Repeat the same cases after model or instruction
changes. Compare [job admission and finalization](jobs.md) with the trial before enabling real users.
