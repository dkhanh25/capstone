---
type: "Playbook"
title: "Backend conventions"
description: "Stack, package layout, layering, HTTP rules, error mapping, configuration, security and logging for the Spring Boot backend."
tags: ["backend"]
status: "draft"
generated: {"by": "claude-code/claude-opus-5-6", "at": "2026-12-22T09:07:29+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D32", "resource": "/docs/decisions/d32.md", "title": "Approved architecture"}, {"id": "D33", "resource": "/docs/decisions/d33.md", "title": "Approved data and API baseline"}, {"id": "RP13", "resource": "/report/research/rp13-rp16-handoff.md", "title": "Stack, test and deployment handoff"}, {"id": "BOOT", "resource": "https://api.spring.io/projects/spring-boot/generations", "title": "Spring Boot support windows, checked 2026-12-22"}]
---

# Backend conventions

Derived from Nam's Spring Boot convention (layered packages, DTO request/response split, MapStruct, Lombok, constructor injection, specifications, centralized constants, profiles) and adjusted where this project's approved contracts or current Spring releases require it. The approved decisions fix Spring Boot, PostgreSQL and the modular monolith; versions, base package and folder name here are proposals until reviewed.

## Where this differs from the source convention

| Source convention | Here | Why |
| --- | --- | --- |
| `StandardResponse<T>` around every body | Return the resource itself | Published schemas set `additionalProperties: false`; a wrapper fails contract validation and breaks the generated client. Confirmed by Nam, 2026-12-22 |
| `StandardResponse.error(...)` | `application/problem+json` with stable `code` and `correlationId` | D33, RFC 9457 |
| `PagedResponse` with totals and page numbers | `{items, nextCursor}` | RP10 §3 |
| Layers at the application root | The same layers inside each business module | D32 modular monolith |
| `/serviceImpl` | `service/impl` | Java package naming; the interface plus implementation split is kept |
| `GenerationType.UUID` | UUID version 7 via `@UuidGenerator` | Time-ordered keys index better and give a stable cursor tiebreak |
| `updatedAt`/`updatedBy` on every entity | Only on mutable heads | Revisions, decisions and disputes are append-only |
| Log business execution at INFO, freely | Metadata only | NFR01-AC04 bans evidence, prompts, tokens and email from logs |
| Boot 3.5.3, Java 17 | Boot 4.2.x, Java 21 | 3.5.x left open-source support on 2026-06-30, 4.0.x leaves on 2026-12-31, 4.2.x runs to 2027-12-31 |

Java 25 is the newer LTS. Move `java.version` once both contributors and the deployment image have it; nothing here depends on it.

## Stack

Maven with the wrapper, one module in `backend/`, base package `com.eterate`. Boot manages Hibernate 7, Jackson 3, Flyway, Testcontainers 2 and Lombok versions; do not pin them. Pin only MapStruct 1.6.3, `lombok-mapstruct-binding` 0.2.0, the Spring Modulith 2.2 BOM and test-only `json-schema-validator` 3.x.

Boot 4 names that older examples get wrong:

- Starters: `spring-boot-starter-webmvc`, `spring-boot-starter-flyway` plus `flyway-database-postgresql`. Each has a matching `-test` starter. A bare `flyway-core` no longer auto-configures migrations.
- Jackson 3 lives in `tools.jackson` (`JsonMapper`); annotations stay in `com.fasterxml.jackson.annotation`.
- `@AutoConfigureMockMvc` and `@WebMvcTest` are in `org.springframework.boot.webmvc.test.autoconfigure`; mock beans use `@MockitoBean`.
- `PostgreSQLContainer` is `org.testcontainers.postgresql`, artifact `testcontainers-postgresql`, and is not generic.
- `422` is `HttpStatus.UNPROCESSABLE_CONTENT`.
- `RestTemplate` is deprecated for removal; call providers with `RestClient`.

Annotation processor order: Lombok, `lombok-mapstruct-binding`, MapStruct. Pass `-Amapstruct.defaultComponentModel=spring` and `-Amapstruct.unmappedTargetPolicy=ERROR` so a forgotten field fails the build.

Leave out until a measurement asks for them: Kafka, Redis, microservices, CQRS, vector stores, reactive stack. D32 lists the conditions that reopen each choice.

## Layout

```text
backend/src/main/java/com/eterate/
  EterateApplication.java
  shared/                 OPEN module: error, web, security, persistence, idempotency
  job/                    durable queue
  account/ catalog/ goal/ evidence/ inference/ planning/ lifecycle/
    package-info.java     @ApplicationModule
    GoalAccess.java       types other modules may use sit at the module root
    controller/ service/ service/impl/ repository/ entity/
    dto/request/ dto/response/ mapper/ specification/ constants/
```

Create a sub-package only when it has a class. Other modules may use only types at a module's root; `ApplicationModules.of(EterateApplication.class).verify()` runs in the test suite and fails on a breach or a cycle. When module A must react to module B, B publishes an event and A listens, which keeps dependencies one-way.

**Use a plain `@EventListener` for anything that affects currentness or access.** It runs inside the publishing transaction. `@ApplicationModuleListener` is asynchronous and runs after commit, so the next read could still return a stale or deleted result, which NFR04-AC01 forbids.

## Layers

- **Controller**: package-private, no logic, no entities, no repository. Takes the owner from `@AuthenticationPrincipal`.
- **Service**: interface plus `@Service @RequiredArgsConstructor` implementation. Class-level `@Transactional(readOnly = true)`, `@Transactional` on writes. No network call inside a transaction.
- **Repository**: every private lookup includes the owner, for example `findByIdAndOwnerId`. A bare `findById` on private data is a defect.
- **DTO**: records. Bean Validation on requests. Enums use the lowercase contract values.
- **Entity**: `@Getter`, protected no-args constructor, a constructor for required fields and intention-named methods. No `@Data`, `@Setter` or `@Builder` that lets callers skip invariants.
- **Constants**: limits and header names in `constants/`; error codes only in the `ErrorCode` enum. Tunable limits are `@ConfigurationProperties` records.
- Time comes from an injected `Clock`. Tests need to move it.

## Clean code and SOLID

Spring's layers plus SOLID are enough here. Keep the code simple: add a pattern or abstraction only when a real second case needs it. Requested by Nam, 2026-12-22.

| Principle | In this codebase |
| --- | --- |
| **S** Single responsibility | A controller handles HTTP, a service runs one business area, a repository reads and writes data, a mapper converts. Split a service when its methods change for unrelated reasons, for example `GoalService` and `ReminderService`. |
| **O** Open/closed | Add behavior by adding a class where variants really exist, for example a new model provider behind the inference adapter or a new job handler per job kind. A plain `switch` on an enum is fine for a small fixed set. |
| **L** Liskov substitution | Every implementation keeps the contract of its interface. The fake and real model adapters accept the same input and report the same failure reasons, so the same tests run on both. |
| **I** Interface segregation | Expose small interfaces to other modules. `GoalAccess` offers only what others need, not all of `GoalService`. |
| **D** Dependency inversion | Use constructor injection. Business code depends on interfaces for the model, email and `Clock`, never on a provider SDK. |

- Give classes and methods names that say what they do; `processData` and `Utils` do not.
- Keep methods short with early returns. Extract a method when a block needs a comment to explain what it does.
- Comment why, not what. Remove dead code instead of commenting it out.
- Avoid repeating a business rule. Two similar lines are not yet a reason for a shared helper.
- Do not add base services, generic CRUD layers, factories or extra wrappers in advance.

## HTTP rules

- `201` create, `200` read or update, `202` plus `Location` for accepted long work.
- Every application response carries a server-generated `X-Correlation-ID`, including `401` and `500`. Ignore a client-supplied one. API responses carry exactly `Cache-Control: no-store`. Set both in the first servlet filter; Spring Security then leaves the cache header alone.
- `ETag` identifies the current revision. Updates send `If-Match`.
- JSON nulls in the contract stay in the body. Do not configure `NON_NULL`.

| Situation | Response |
| --- | --- |
| Broken JSON; missing or malformed `Idempotency-Key`; bad query parameter | `400 invalid_request` |
| No valid session | `401 authentication_required` plus `WWW-Authenticate` |
| Missing catalog role | `403 catalog_permission_required` |
| Unknown, foreign or deleted resource; path ID that does not parse | `404 resource_not_found`, no detail |
| State, expected-pointer or idempotency conflict | `409` with the operation's code |
| Stale `If-Match` | `412 stale_revision` |
| Well-formed JSON that violates the schema or a business input rule | `422` with **that operation's** code: `invalid_goal`, `invalid_priority`, `invalid_plan_step`, `invalid_dispute`, `invalid_input` |
| Admission or rate limit | `429` plus `Retry-After` |
| Storage unavailable | `503 service_unavailable` |

Four traps, each covered by a passing test in a trial build on 2026-12-22 (Boot 4.2.1, Java 21, PostgreSQL 17):

1. **A constraint on any header or query parameter moves body violations** from `MethodArgumentNotValidException` into `HandlerMethodValidationException`. Inspect `getParameterValidationResults()`: if every failing parameter has `@RequestBody`, answer `422`; otherwise `400`.
2. **`HttpMessageNotReadableException` covers both cases.** Cause `StreamReadException` or none is `400`; any other cause is the operation's `422`. Put the code on the handler method with a small `@InvalidBody(ErrorCode.X)` annotation and read it through `HandlerMapping.BEST_MATCHING_HANDLER_ATTRIBUTE`.
3. **Unknown properties are accepted by default.** Set `spring.jackson.deserialization.fail-on-unknown-properties: true`.
4. **Required but nullable fields** such as `expectedPriorityId` need `@JsonProperty(required = true)` without `@NotNull`, so an absent key fails and an explicit `null` passes.

`ErrorCode` holds status, title and code; the problem `type` is `/problems/` plus the code with hyphens. Services throw `ApiException(ErrorCode)`; one `@RestControllerAdvice` renders everything. The security entry point and access-denied handler delegate to `handlerExceptionResolver`, so `401` and `403` use the same renderer. A CSRF failure is also an `AccessDeniedException`; give it its own code when the account contract defines one rather than reporting a catalog permission problem.

## Security

Every route needs authentication except account creation, sign-in, recovery and health. Catalog writes use method security with a role; ownership is checked in the service, since a role cannot express it.

Session transport is **open: Nam and Khánh decide it together**. Until a decision is recorded, do not pick one in code; keep authentication behind `CurrentUser` so other slices can proceed, and authenticate tests directly. Requirements to meet: immediate revocation on sign-out, recovery and account deletion; no secret readable by the SPA; same-origin deployment. Option recommended for that discussion: an opaque random token in an `HttpOnly; Secure; SameSite` cookie, stored hashed in `auth_session`, with CSRF protection. The source convention's stateless JWT would still need a per-request revocation lookup, which removes its advantage. Spring's own `HttpSession` stays off either way.

## Configuration

`application.yml` plus `dev`, `test` and `prod` profiles; values from environment variables, with a committed `.env.example` holding names only.

- `spring.jpa.open-in-view: false`, `ddl-auto: validate`, `server.shutdown: graceful`.
- The inference adapter defaults to `fake`. Refuse to start a paid adapter without run and period cost bounds.
- Readiness includes the database: `management.endpoint.health.group.readiness.include: readinessState,db`.
- Neon: the application may use the pooled URL; Flyway and `pg_dump` need the direct one (`spring.flyway.url`). Keep the Hikari pool small and size it so inference slots cannot starve requests.
- The demo host is small and sleeps. Cap heap relative to container memory and measure cold start before promising a figure.

## Logging

`@Slf4j`, structured output, correlation ID in MDC. Log route template, status, duration, error code, run and job IDs, attempt and token counts. Never log evidence, prompts, model output, dispute reasons, tokens or email addresses, and never put them in exception messages. Log an unexpected exception once, in the advice.
