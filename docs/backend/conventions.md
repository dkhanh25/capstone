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

Derived from Nam's Spring Boot convention (layered packages, DTO request/response split, MapStruct, Lombok, constructor injection, specifications, centralized constants, profiles) and adjusted where this project's approved contracts or current Spring releases require it. The approved decisions fix Spring Boot, PostgreSQL and the single monolithic application; versions, base package and folder name here are proposals until reviewed.

## Where this differs from the source convention

| Source convention | Here | Why |
| --- | --- | --- |
| `StandardResponse<T>` around every body | Return the resource itself | Published schemas set `additionalProperties: false`; a wrapper fails contract validation and breaks the generated client. Confirmed by Nam, 2026-12-22 |
| `StandardResponse.error(...)` | `application/problem+json` with stable `code` and `correlationId` | D33, RFC 9457 |
| `PagedResponse` with totals and page numbers | `{items, nextCursor}` | RP10 §3 |
| `/serviceImpl` | `service/impl` | Java package naming; the interface plus implementation split is kept |
| `GenerationType.UUID` | UUID version 7 via `@UuidGenerator` | Time-ordered keys index better and give a stable cursor tiebreak |
| `updatedAt`/`updatedBy` on every entity | Only on mutable heads | Revisions, decisions and disputes are append-only |
| Log business execution at INFO, freely | Metadata only | NFR01-AC04 bans evidence, prompts, tokens and email from logs |
| Boot 3.5.3, Java 17 | Boot 4.2.x, Java 21 | 3.5.x left open-source support on 2026-06-30, 4.0.x leaves on 2026-12-31, 4.2.x runs to 2027-12-31 |

Java 25 is the newer LTS. Move `java.version` once both contributors and the deployment image have it; nothing here depends on it.

## Stack

Maven with the wrapper, one module in `backend/`, base package `com.eterate`. Boot manages Hibernate 7, Jackson 3, Flyway, Testcontainers 2 and Lombok versions; do not pin them. Pin only MapStruct 1.6.3, `lombok-mapstruct-binding` 0.2.0 and test-only `json-schema-validator` 3.x and ArchUnit 1.5.x.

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

Package by layer: one root package per technical role, as Nam decided on 2026-12-22. There is no package per business area.

```text
backend/src/main/java/com/eterate/
  EterateApplication.java
  common/
    constants/            header names, limits
    dto/                  records passed between layers inside the backend
    dto/request/          request records
    dto/response/         response records
    entity/               JPA entities and their base classes
    enums/                states and ErrorCode
  config/                 Spring configuration and @ConfigurationProperties
  controller/             REST endpoints
  service/                interfaces
  service/impl/           implementations
  repository/             data access
  specification/          optional query filters
  mapper/                 MapStruct mappers between entity and DTO
  security/               signed-in user and authentication
  filter/                 servlet filters
  exception/              ApiException, its subclasses and the global handler
  job/                    background job loop and handlers
  integration/            adapters for the model and email providers
  util/                   small stateless helpers
```

- Create a package only when it has a class.
- Name classes after the business area, for example `GoalController`, `GoalService`, `GoalRepository`. The area list in [the domain map](domain-map.md#modules-and-endpoint-inventory) gives the names and ownership, not packages.
- Calls go one way: controller to service to repository. A controller never touches a repository or an entity. `ArchitectureTests` fails the build on a breach.
- A service may call another service's interface. If two services would call each other, move the shared rule into a third one or publish an event.
- The runtime is still the single application and database of D32. The report calls it a *modular* monolith with seven areas; that wording needs syncing with this layout.

**Use a plain `@EventListener` for anything that affects currentness or access.** It runs inside the publishing transaction. An asynchronous or after-commit listener would let the next read return a stale or deleted result, which NFR04-AC01 forbids.

## Layers

- **Controller**: no logic, no entities, no repository. Takes the owner from `@AuthenticationPrincipal`.
- **Service**: interface plus `@Service @RequiredArgsConstructor` implementation. Class-level `@Transactional(readOnly = true)`, `@Transactional` on writes. No network call inside a transaction.
- **Repository**: every private lookup includes the owner, for example `findByIdAndOwnerId`. A bare `findById` on private data is a defect. Use Spring Data JPA: a derived method first, then JPQL or HQL in `@Query`, then a native `@Query` when PostgreSQL syntax has no HQL form. Do not use `JdbcClient` or `JdbcTemplate`.
- **DTO**: `<Action><Area>Request` in `common/dto/request` and `<Area>Response` in `common/dto/response`, for example `CreateGoalRequest` and `GoalResponse`. Java records, as in the Spring guides and Spring Data reference: immutable, no setters, no Lombok. Bean Validation goes on request components. Never put an entity in a DTO. Enums use the lowercase contract values.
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
| **I** Interface segregation | Keep service interfaces small and focused. Split one when callers need only a part of it. |
| **D** Dependency inversion | Use constructor injection. Business code depends on interfaces for the model, email and `Clock`, never on a provider SDK. |

- Give classes and methods names that say what they do; `processData` and `Utils` do not.
- Keep methods short with early returns. Extract a well-named method when a block is hard to follow.
- **Write no comments in backend code**: no `//`, `/* */` or Javadoc in Java, and none in SQL, YAML or XML. Names, small methods and tests must explain the code; a reason that does not fit goes into `docs/backend`. Remove dead code. Requested by Nam, 2026-12-22.
- Avoid repeating a business rule. Two similar lines are not yet a reason for a shared helper.
- Do not add base services, generic CRUD layers, factories or extra wrappers in advance.

## Code style

Chosen by Nam on 2026-12-22 to match an earlier project.

- Indent Java with 4 spaces, never tabs.
- Production classes and their API methods are `public`, including controllers, configuration classes and `@Bean` methods. Test classes stay package-private, as JUnit recommends.
- One type per file in production code. Small sample records may stay inside a test class.
- Write the type of a local variable; do not use `var`. Use a plain `instanceof` and cast instead of pattern matching.
- Name the exception in `@ExceptionHandler(SomeException.class)` and give each handler method its own name.
- Use plain `@Configuration`.
- A helper class is `final` with a private constructor and `static` methods. Do not use `@UtilityClass`.

## HTTP rules

- `201` create, `200` read or update, `202` plus `Location` for accepted long work.
- Every application response carries a server-generated `X-Correlation-ID`, including `401` and `500`. Ignore a client-supplied one. API responses carry exactly `Cache-Control: no-store`. Set both in the first servlet filter; Spring Security then leaves the cache header alone.
- `ETag` identifies the current revision. Updates send `If-Match`.
- Controllers map under `ApiPaths.V1`. Lists take `cursor` and `limit`, read `limit + 1` rows and return `PageResponse`; `CursorCodec` encodes a small position record and rejects a bad cursor with `400`.
- A `PATCH` body uses `Change<T>` for each field: omitted keeps the value, `null` clears it. Use it too for an optional field that must not be `null`, as in `StepDraft`. Constraints go on the type argument, as in `UpdateGoalRequest`.
- Text fields take `@NonBlankText`, which also refuses the NUL character and unpaired surrogates, since PostgreSQL cannot store them. Trim names and notes, but keep evidence text exactly as submitted: citations point into it.
- Limits count Unicode code points: use `@CodePointLength`, not `@Size`.
- Enum query parameters use the contract's lowercase values. Spring also accepts the constant name and treats an empty value as absent.
- JSON nulls in the contract stay in the body. Do not configure `NON_NULL`.

| Situation | Response |
| --- | --- |
| Broken JSON; missing or malformed `Idempotency-Key`; bad query parameter | `400 invalid_request` |
| No valid session | `401 authentication_required` plus `WWW-Authenticate` |
| Missing catalog role | `403 forbidden` |
| Unknown, foreign or deleted resource; path ID that does not parse | `404 resource_not_found`, no detail |
| State, expected-pointer or idempotency conflict | `409` with the operation's code |
| Stale `If-Match` | `412 stale_revision` |
| Well-formed JSON that violates the schema or a business input rule | `422` with **that operation's** code: `invalid_goal`, `invalid_priority`, `invalid_plan_step`, `invalid_dispute`, `invalid_input` |
| Admission or rate limit | `429` plus `Retry-After` |
| Storage unavailable | `503 service_unavailable` |

Five traps, each covered by a passing test (Boot 4.2.1, Java 21, PostgreSQL 17):

1. **A constraint on any header or query parameter moves body violations** from `MethodArgumentNotValidException` into `HandlerMethodValidationException`. Inspect `getParameterValidationResults()`: if every failing parameter has `@RequestBody`, answer `422`; otherwise `400`.
2. **`HttpMessageNotReadableException` covers both cases.** Cause `StreamReadException` or none is `400`; any other cause is the operation's `422`. Put the code on the handler method with a small `@InvalidBody(ErrorCode.X)` annotation and read it through `HandlerMapping.BEST_MATCHING_HANDLER_ATTRIBUTE`. When a group of fields has its own code, add `@InvalidFields` to the controller, as in `EvidenceController`; it applies only if every invalid field is in the group. Jackson stops at the first value of the wrong type, so a wrong type in the group hides problems in other fields until it is fixed.
3. **Unknown properties are accepted by default.** Set `spring.jackson.deserialization.fail-on-unknown-properties: true`.
4. **Required but nullable fields** such as `expectedPriorityId` need `@JsonProperty(required = true)` without `@NotNull`, so an absent key fails and an explicit `null` passes.
5. **Jackson converts types silently.** `15.5` becomes `15`, `5` becomes `"5"` and an empty ID becomes `null`. `application.yaml` and `JsonConfig` turn this off. An ID that fits the contract pattern but is not a UUID answers `404`; any other malformed ID is the operation's `422`.

`ErrorCode` holds status, title and code; the problem `type` is `/problems/` plus the code with hyphens. Services throw a subclass of the abstract `ApiException`: `NotFoundException`, `ConflictException`, `StaleRevisionException`, `BadRequestException` or `InvalidInputException`. One `@RestControllerAdvice` renders everything. The security entry point and access-denied handler delegate to `handlerExceptionResolver`, so `401` and `403` use the same renderer.

## Security

[D36](../decisions/d36.md) replaces the earlier cookie proposal and is approved in [D39](../decisions/d39.md). Public API exceptions are registration, login, verification and recovery, plus health. All other routes require an opaque bearer token. Use role checks for catalog writes and service-level ownership checks for private data. Keep authentication behind `CurrentUser`.

The SPA can read this credential. Follow [UC00](../../contracts/uc00-accounts/README.md). Store token hashes and check revocation and both expiry limits per request. Keep Spring HttpSession off. Reassess CSRF before accepting ambient credentials. `BearerTokenFilter` checks the token through `SessionService` on every request, which is why the security package may call services.

- Each valid request writes the new idle expiry once. Measure that load in BE-44 before trading accuracy for fewer writes.
- Passwords use PBKDF2-SHA256 with 600,000 iterations and are normalized to NFC first, so Vietnamese typed on different keyboards matches. BCrypt was not chosen because it ignores or refuses input past 72 bytes. Hash outside a transaction: it takes about 0.2 seconds and would hold one of the few database connections. `AccountServiceImpl`, `RecoveryServiceImpl` and `SessionServiceImpl` therefore open short transactions with `TransactionTemplate`.
- A registration waits in `account_registration` until its link and password are confirmed. Several may exist for one email, so a stranger cannot reserve someone else's address.
- A password reset and a sign-in both lock the account row, and the sign-in checks that the password hash has not changed since it was verified. Otherwise a sign-in with the old password could open a session just after the reset ended them all.
- `RateLimitService` counts by hashed subject. nginx has no request limit yet, so a flood of different emails can still use CPU.
- Authorities are the contract roles `learner` and `operator`.

## Email

Publish an `EmailMessage` inside the transaction. `EmailDispatcher` sends it after the commit on one background thread, so a slow server never delays a response or reveals whether an account exists. A failed email is logged by exception type only and is not retried; the user asks for another. In development open `http://localhost:8025` to read the mail.

Each email has an HTML and a plain text file in `resources/email`, filled by `EmailTemplate`. Write formal Vietnamese. Keep the logo as the attached PNG in one color: Gmail blocks SVG and embedded images, and its dark mode would hide black lettering. Center the column with equal margins.

## Configuration

`application.yaml` plus `dev` and `prod` profiles; values from environment variables, with a committed `.env.example` holding names only. `./mvnw spring-boot:run` uses `dev` and starts PostgreSQL from `compose.yaml`; Docker must be running.

- `spring.jpa.open-in-view: false`, `ddl-auto: validate`, `server.shutdown: graceful`.
- The inference adapter defaults to `fake`. Refuse to start a paid adapter without run and period cost bounds.
- Readiness includes the database: `management.endpoint.health.group.readiness.include: readinessState,db`.
- Neon: the application may use the pooled URL; Flyway and `pg_dump` need the direct one (`spring.flyway.url`). Keep the Hikari pool small and size it so inference slots cannot starve requests.
- Let Neon sleep: keep `minimum-idle: 0` and the 2-minute `idle-timeout` in the production profile, and use liveness for container checks ([D40](../decisions/d40.md)). Do not set a database session time zone; instants stay in UTC. Cap heap relative to container memory.

## Logging

`@Slf4j`, structured output, correlation ID in MDC. Log route template, status, duration, error code, run and job IDs, attempt and token counts. Never log evidence, prompts, model output, dispute reasons, tokens or email addresses, and never put them in exception messages. Log an unexpected exception once, in the advice.
