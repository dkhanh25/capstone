---
type: "Playbook"
title: "Backend testing"
description: "Test layers, contract validation, deterministic race cases and fast commands for the Spring Boot backend."
tags: ["backend"]
status: "draft"
generated: {"by": "claude-code/claude-opus-5-6", "at": "2026-12-22T07:06:52+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D33", "resource": "/docs/decisions/d33.md", "title": "Approved data and API baseline"}, {"id": "RP14", "resource": "/report/research/rp13-rp16-handoff.md", "title": "Test plan handoff"}, {"id": "QM", "resource": "/docs/research/quality-measurement-contract.md", "title": "Workload profiles"}]
---

# Backend testing

| Layer | Covers | Tools |
| --- | --- | --- |
| Unit | Aggregation, state transitions, locators, cursors, normalization | JUnit, AssertJ, no Spring |
| Contract | Bodies and fixtures against `contracts/**/openapi.yaml` | `json-schema-validator` |
| Integration | HTTP → service → PostgreSQL, security, concurrency, jobs | `@SpringBootTest`, MockMvc, Testcontainers |
| Architecture | Direction of calls between layers | ArchUnit, `ArchitectureTests` |

Use PostgreSQL, never H2: `skip locked`, `on conflict`, deferred keys and `jsonb` are the behavior under test. Mock only external providers, through the fake adapter.

## One context, one database

Put `@SpringBootTest`, `@AutoConfigureMockMvc` and the test configuration behind one annotation. Each distinct combination of beans, properties or `@MockitoBean` starts another context and container, which is the usual cause of a slow suite.

```java
@TestConfiguration(proxyBeanMethods = false)
class Config {
  @Bean @ServiceConnection PostgreSQLContainer postgres() { return new PostgreSQLContainer("postgres:17-alpine"); }
  @Bean @Primary MutableClock testClock() { return new MutableClock(); }
}
```

Match the image to the deployed PostgreSQL major version. Isolate tests by creating a fresh owner per test. Avoid `@Transactional` on tests of concurrency, deferred constraints or after-commit behavior: it hides exactly what they check. Reset the clock before each test.

## Contract checks

```java
private static final SchemaRegistry REGISTRY =
    SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12, b -> b.schemas(ContractSchemas::load));

static void assertMatches(String contract, String schema, String json) {
  var at = SchemaLocation.of("https://eterate.test/" + contract + "/openapi.yaml#/components/schemas/" + schema);
  assertThat(REGISTRY.getSchema(at).validate(json, InputFormat.JSON)).as("%s#%s", contract, schema).isEmpty();
}
```

`load` maps that prefix to a file under `contracts/` and returns its text. A plain `file:` location did not load in the trial build. Schema validation does not cover status or headers, so assert those too.

Fixture IDs such as `g1` are aliases. Map each to a generated UUID when seeding, and translate before comparing bodies.

`@IntegrationTest` replaces `InferenceDispatcher`, so admitted jobs wait until a test calls the worker. `@LiveWorkerTest` keeps it and starts a second context; use it only for wake-up and end-to-end cases such as `FirstSliceTests`. `ScriptedModel` stands in for the model, and its script may move the clock or edit data to act during the call.

`TestInbox` replaces the email server and waits for the background thread before answering. `ApiClient` in the test support package sends a request as a user, walks every page of a list and checks the body and `no-store` header against a contract.

## Cases that earn their cost

- Foreign, unknown, malformed and deleted IDs return the same `404`.
- `400` versus `422` for broken JSON, blank text, a missing nullable key, an unknown property and a bad key header. Include an operation that has both a constrained header and a body.
- Eight simultaneous submits with one key: one stored result, eight identical bodies.
- Same key with another body is `409`; a rejected write does not consume its key.
- Two tabs with one `ETag`: one `200`, one `412`, two revisions.
- Restart: generation 1 expires, generation 2 claims, generation 1 cannot finish.
- Late output after the deadline, after cancel and after delete commits nothing.
- Evidence edited mid-run: the result is `historical`.
- Cross-owner link rejected by the database itself.
- Two requests for the last budget unit: one admitted.

Drive time with the mutable clock, not `sleep`. Use a latch or a pool where the race itself is the subject.

Name tests after behavior and mention the AC, for example `FR05-AC05`, so results can be traced.

## Commands

```bash
./mvnw -q test-compile                       # once
./mvnw surefire:test -Dtest=GoalApiTest      # one class while iterating
./mvnw verify                                # everything, before reporting done
```

GitHub Actions runs the same `verify` on Linux for pull requests and pushes to `main` that touch `backend/` or `contracts/`.

After compiling once, independent groups can run in parallel with `surefire:test -Dtest=…` and a different `-Dsurefire.reportNameSuffix` each. Docker must be running. If a parallel group fails with `Could not find a valid Docker environment`, rerun that group alone before looking for a code fault. `JAVA_HOME` must point at an installed JDK 21.

Passing tests show the listed cases hold. They do not establish W1/W2 latency, model quality or recovery targets; those need their own [measured runs](../research/quality-measurement-contract.md).
