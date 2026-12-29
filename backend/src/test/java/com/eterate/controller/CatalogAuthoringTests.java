package com.eterate.controller;

import static com.eterate.support.TestUsers.signedInAs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.ContractFixtures;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestCriteria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class CatalogAuthoringTests {

    private static final String CONTRACT = "uc07-catalog";
    private static final String CRITERIA = "/api/v1/catalog/criteria";
    private static final String HISTORY = "/api/v1/catalog/versions";
    private static final String VERSIONS = HISTORY + "/";

    @Autowired
    ApiClient api;

    @Autowired
    JsonMapper json;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    MutableClock clock;

    private UUID operator;
    private String code;

    @BeforeEach
    void setUp() {
        clock.reset();
        operator = accounts.create();
        code = TestCriteria.newCode();
    }

    @Test
    void fr15Ac01DraftKeepsItsIdentityConditionsAndSourcesButLearnersCannotSeeIt() throws Exception {
        JsonNode draft = expectVersion(create(content()), 201, "draft");

        assertThat(draft.get("code").asString()).isEqualTo(code);
        assertThat(draft.get("versionLabel").asString()).isEqualTo("0.1");
        assertThat(draft.get("content")).isEqualTo(content());
        assertThat(draft.get("validReview").isNull()).isTrue();
        assertThat(publishedVersions()).isEmpty();
        assertThat(pin(draft).getStatus()).isEqualTo(404);
    }

    @Test
    void fr15Ac02And03DraftIsPublishedOnlyAfterANamedReview() throws Exception {
        MockHttpServletResponse created = create(content());
        MockHttpServletResponse approved = review(created, "approved");
        JsonNode review = expectVersion(approved, 201, "draft").get("validReview");

        assertThat(review.get("reviewerName").asString()).isEqualTo("Test");
        assertThat(review.get("reviewerRole").asString()).isEqualTo("Cộng tác viên");
        assertThat(review.get("reviewedAt").asString()).isNotBlank();
        assertThat(publishedVersions()).isEmpty();

        JsonNode published = expectVersion(publish(approved, review.get("id").asString()), 200, "published");

        assertThat(published.get("publishedAt").asString()).isEqualTo(clock.instant().toString());
        assertThat(publishedVersions()).containsExactly(id(published));
        assertThat(pin(published).getStatus()).isEqualTo(201);
    }

    @Test
    void draftWithoutAnApprovedReviewCannotBePublished() throws Exception {
        MockHttpServletResponse created = create(content());
        expectProblem(publish(created, UUID.randomUUID().toString()), 409, "catalog_review_required");
        expectProblem(publish(created, "cr9"), 409, "catalog_review_required");

        MockHttpServletResponse rejected = review(created, "changes_requested");
        expectProblem(publish(rejected, reviewId(rejected)), 409, "catalog_review_required");
        assertThat(publishedVersions()).isEmpty();
    }

    @Test
    void editingClearsTheReviewAndReplacesTheWholeContent() throws Exception {
        MockHttpServletResponse approved = review(create(content()), "approved");
        String staleReview = reviewId(approved);
        ObjectNode changed = content();
        changed.set("conditions", json.readTree("""
                [{"ref": "R2", "title": "Hai", "text": "Nội dung hai."},
                 {"ref": "R1", "title": "Một", "text": "Nội dung một."}]"""));

        MockHttpServletResponse edited = edit(approved, changed);

        JsonNode draft = expectVersion(edited, 200, "draft");
        assertThat(draft.get("content")).isEqualTo(changed);
        assertThat(draft.get("validReview").isNull()).isTrue();
        assertThat(edited.getHeader(HttpHeaders.ETAG)).isNotEqualTo(approved.getHeader(HttpHeaders.ETAG));
        expectProblem(publish(edited, staleReview), 409, "catalog_review_required");
    }

    @Test
    void editingOnlyTheConditionsAlsoMovesTheTag() throws Exception {
        MockHttpServletResponse created = create(content());
        ObjectNode changed = content();
        ((ObjectNode) changed.at("/conditions/0")).put("text", "Nêu hành vi và kết quả mong đợi.");

        MockHttpServletResponse edited = edit(created, changed);

        expectVersion(edited, 200, "draft");
        expectProblem(edit(created, content()), 412, "stale_revision");
    }

    @Test
    void fr15Ac03IncompleteDraftIsSavedButNamesEveryMissingFieldOnPublish() throws Exception {
        MockHttpServletResponse created = create(emptyContent());
        expectVersion(created, 201, "draft");
        MockHttpServletResponse approved = review(created, "approved");

        JsonNode problem = expectProblem(publish(approved, reviewId(approved)), 422, "invalid_criterion");

        assertThat(problem.get("errors").findValuesAsString("pointer")).containsExactly("#/content/domain",
                "#/content/taskDepth", "#/content/goalContext", "#/content/conditions", "#/content/acceptedEvidence",
                "#/content/inferenceLimits", "#/content/supportAnchors", "#/content/examples", "#/content/sources",
                "#/content/adaptationRationale");
        assertThat(publishedVersions()).isEmpty();
    }

    @Test
    void fr15Ac04NewVersionLeavesThePublishedOneAlone() throws Exception {
        JsonNode first = publishNew();
        String criterion = first.get("criterionId").asString();

        MockHttpServletResponse second = addVersion(criterion, "0.2");
        assertThat(publishedVersions()).containsExactly(id(first));
        expectProblem(addVersion(criterion, "0.2"), 409, "catalog_identity_exists");
        MockHttpServletResponse approved = review(second, "approved");
        JsonNode published = expectVersion(publish(approved, reviewId(approved)), 200, "published");

        assertThat(publishedVersions()).containsExactly(id(published), id(first));
    }

    @Test
    void fr15Ac05RetiredVersionCannotBeSelectedAgain() throws Exception {
        MockHttpServletResponse published = publishNewResponse();
        JsonNode version = read(published);

        JsonNode retired = expectVersion(retire(published), 200, "retired");

        assertThat(retired.get("retiredAt").asString()).isEqualTo(clock.instant().toString());
        assertThat(retired.get("content")).isEqualTo(version.get("content"));
        assertThat(publishedVersions()).isEmpty();
        assertThat(pin(retired).getStatus()).isEqualTo(409);
    }

    @Test
    void publishedAndRetiredContentIsImmutable() throws Exception {
        MockHttpServletResponse published = publishNewResponse();
        expectProblem(edit(published, content()), 409, "invalid_transition");
        expectProblem(review(published, "approved"), 409, "invalid_transition");
        expectProblem(publish(published, reviewId(published)), 409, "invalid_transition");

        MockHttpServletResponse retired = retire(published);
        expectProblem(edit(retired, content()), 409, "invalid_transition");
        expectProblem(retire(retired), 409, "invalid_transition");
        expectProblem(retire(create(content(), TestCriteria.newCode(), "k-draft")), 409, "invalid_transition");
    }

    @Test
    void codeIsUniqueEvenWhenTwoOperatorsCreateItTogether() throws Exception {
        List<MockHttpServletResponse> responses = Concurrently.run(3,
                () -> create(content(), code, UUID.randomUUID().toString()));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(201, 409, 409);
        expectProblem(create(content(), code, "again"), 409, "catalog_identity_exists");
    }

    @Test
    void retryReturnsTheFirstAnswerAndAnotherBodyIsAConflict() throws Exception {
        MockHttpServletResponse created = create(content(), code, "same-key");
        MockHttpServletResponse replayed = create(content(), code, "same-key");
        assertThat(replayed.getContentAsString()).isEqualTo(created.getContentAsString());
        assertThat(replayed.getHeader(HttpHeaders.ETAG)).isEqualTo(created.getHeader(HttpHeaders.ETAG));
        expectProblem(create(emptyContent(), code, "same-key"), 409, "idempotency_conflict");

        MockHttpServletResponse reviewed = review(created, "approved", "review-key");
        assertThat(review(created, "approved", "review-key").getContentAsString())
                .isEqualTo(reviewed.getContentAsString());
        assertThat(jdbc.sql("select count(*) from criterion_review where criterion_version_id = :id")
                .param("id", UUID.fromString(id(read(created)))).query(Long.class).single()).isEqualTo(1);
    }

    @Test
    void onlyOneOfTwoSimultaneousEditsIsSaved() throws Exception {
        MockHttpServletResponse created = create(content());
        ObjectNode changed = content().put("title", "Tên khác");

        List<MockHttpServletResponse> responses = Concurrently.run(3, () -> edit(created, changed));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(200, 412, 412);
    }

    @Test
    void outdatedReviewIsNotSaved() throws Exception {
        MockHttpServletResponse created = create(content());
        edit(created, content().put("title", "Tên khác"));

        expectProblem(review(created, "approved"), 412, "stale_revision");
    }

    @Test
    void operatorReopensADraftAfterReloadingAndFinishesIt() throws Exception {
        String draft = id(read(review(create(content()), "approved")));

        assertThat(versions("?status=draft")).contains(draft);
        MockHttpServletResponse reopened = send(get(VERSIONS + draft), null);
        JsonNode version = expectVersion(reopened, 200, "draft");
        assertThat(version.get("content")).isEqualTo(content());

        expectVersion(publish(reopened, reviewId(reopened)), 200, "published");
        assertThat(versions("?status=draft")).doesNotContain(draft);
    }

    @Test
    void fr15Ac05HistoryKeepsEveryVersionWithItsReviewAndDates() throws Exception {
        JsonNode retired = read(retire(publishNewResponse()));
        String criterion = retired.get("criterionId").asString();
        JsonNode draft = read(addVersion(criterion, "0.2"));

        assertThat(history("?limit=1&criterionId=" + criterion)).containsExactly(draft, retired);
        assertThat(retired.at("/validReview/reviewerName").asString()).isEqualTo("Test");
        assertThat(retired.get("publishedAt").isNull()).isFalse();
        assertThat(history("?status=retired&criterionId=" + criterion)).containsExactly(retired);
        assertThat(history("?criterionId=" + UUID.randomUUID())).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = { "?status=wrong", "?criterionId=wrong", "?cursor=wrong", "?limit=0" })
    void invalidHistoryQueryIs400(String query) throws Exception {
        expectProblem(send(get(HISTORY + query), null), 400, "invalid_request");
    }

    @Test
    void draftsAndHistoryAreOnlyForOperators() throws Exception {
        String draft = id(read(create(content())));

        expectProblem(api.send(operator, get(HISTORY)), 403, "forbidden");
        expectProblem(api.send(operator, get(VERSIONS + draft)), 403, "forbidden");
        expectProblem(api.send(get(HISTORY)), 401, "authentication_required");
        expectProblem(send(get(VERSIONS + UUID.randomUUID()), null), 404, "resource_not_found");
    }

    @Test
    void fr15Ac06OnlyOperatorsMayWriteAndTheRoleOpensNoPrivateRecord() throws Exception {
        String body = createBody(content(), code);
        MockHttpServletRequestBuilder learner = post(CRITERIA).header("Idempotency-Key", "k-1");
        expectProblem(api.send(operator, learner, body), 403, "forbidden");
        expectProblem(api.send(operator, post(CRITERIA), "{"), 403, "forbidden");
        expectProblem(api.send(operator, patch(VERSIONS + UUID.randomUUID()), "{}"), 403, "forbidden");
        expectProblem(api.send(post(CRITERIA), body), 401, "authentication_required");

        UUID owner = accounts.create();
        String goal = read(api.send(owner, post("/api/v1/goals").header("Idempotency-Key", "k-1"), """
                {"title": "Riêng tư", "skillContext": null, "minutesPerSession": null, "criteria": []}"""))
                .get("id").asString();
        assertThat(send(get("/api/v1/goals/" + goal), null).getStatus()).isEqualTo(404);
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "/reviews", "/publish", "/retire" })
    void unknownVersionIs404(String action) throws Exception {
        String path = VERSIONS + UUID.randomUUID() + action;
        String body = switch (action) {
            case "/reviews" -> reviewBody("approved");
            case "/publish" -> "{\"reviewId\": \"cr9\"}";
            case "/retire" -> null;
            default -> contentBody(content());
        };
        MockHttpServletRequestBuilder request = action.isEmpty() ? patch(path) : post(path);

        expectProblem(send(request.header("If-Match", "\"x-1\"").header("Idempotency-Key", "k"), body), 404,
                "resource_not_found");
    }

    @Test
    void unknownCriterionIs404AndMissingHeadersAre400() throws Exception {
        expectProblem(addVersion(UUID.randomUUID().toString(), "0.2"), 404, "resource_not_found");
        expectProblem(send(post(CRITERIA), createBody(content(), code)), 400, "invalid_request");
        String draft = id(read(create(content())));
        expectProblem(send(patch(VERSIONS + draft), contentBody(content())), 400, "invalid_request");
        expectProblem(send(post(VERSIONS + draft + "/retire").header("If-Match", "no-quotes"), null), 400,
                "invalid_request");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "/code | \"swe-tst-02\" | #/code",
            "/versionLabel | \"v1\" | #/versionLabel",
            "/content/title | null | #/content/title",
            "/content/title | \" \" | #/content/title",
            "/content/taskDepth | \"D4\" | -",
            "/content/examples | null | #/content/examples",
            "/content/examples/0/kind | \"wrong\" | -",
            "/content/conditions/0/ref | \"R 1\" | #/content/conditions/0/ref",
            "/content/conditions/1/ref | \"R1\" | #/content/conditions/1/ref",
            "/content/sources/0/url | \"http://example.test\" | #/content/sources/0/url",
            "/content/sources/0/accessedOn | \"2026-02-30\" | #/content/sources/0/accessedOn",
            "/content/supportAnchors/partial | null | #/content/supportAnchors/partial",
            "/content/extra | 1 | -" })
    void invalidContentIs422(String path, String value, String pointer) throws Exception {
        JsonNode body = json.readTree(createBody(content(), code));
        int field = path.lastIndexOf('/');
        ((ObjectNode) body.at(path.substring(0, field))).set(path.substring(field + 1), json.readTree(value));

        JsonNode problem = expectProblem(send(post(CRITERIA).header("Idempotency-Key", "k"), body.toString()), 422,
                "invalid_criterion");

        if (pointer != null) {
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        }
    }

    @Test
    void leftOutFieldIsNotTheSameAsNull() throws Exception {
        ObjectNode incomplete = emptyContent();
        incomplete.remove("domain");

        expectProblem(create(incomplete), 422, "invalid_criterion");
    }

    static Stream<Path> catalogDrafts() throws IOException {
        try (Stream<Path> files = Files.list(Path.of("..", "catalog"))) {
            return files.filter(file -> file.toString().endsWith(".json")).toList().stream();
        }
    }

    @ParameterizedTest
    @MethodSource("catalogDrafts")
    void everyCatalogDraftIsCompleteEnoughToPublish(Path file) throws Exception {
        clock.advance(Duration.ofDays(30));
        ObjectNode request = (ObjectNode) json.readTree(file.toFile());

        MockHttpServletResponse approved = review(create((ObjectNode) request.get("content")), "approved");
        JsonNode published = expectVersion(publish(approved, reviewId(approved)), 200, "published");

        assertThat(published.get("content")).isEqualTo(request.get("content"));
    }

    private JsonNode publishNew() throws Exception {
        return read(publishNewResponse());
    }

    private MockHttpServletResponse publishNewResponse() throws Exception {
        MockHttpServletResponse approved = review(create(content()), "approved");
        MockHttpServletResponse published = publish(approved, reviewId(approved));
        expectVersion(published, 200, "published");
        return published;
    }

    private MockHttpServletResponse create(ObjectNode content) throws Exception {
        return create(content, code, UUID.randomUUID().toString());
    }

    private MockHttpServletResponse create(ObjectNode content, String withCode, String key) throws Exception {
        return send(post(CRITERIA).header("Idempotency-Key", key), createBody(content, withCode));
    }

    private MockHttpServletResponse addVersion(String criterion, String label) throws Exception {
        ObjectNode body = json.createObjectNode().put("versionLabel", label);
        body.set("content", content());
        return send(post(CRITERIA + "/" + criterion + "/versions")
                .header("Idempotency-Key", UUID.randomUUID().toString()), body.toString());
    }

    private MockHttpServletResponse edit(MockHttpServletResponse read, ObjectNode content) throws Exception {
        return send(patch(VERSIONS + id(read(read))).header("If-Match", read.getHeader("ETag")), contentBody(content));
    }

    private MockHttpServletResponse review(MockHttpServletResponse read, String outcome) throws Exception {
        return review(read, outcome, UUID.randomUUID().toString());
    }

    private MockHttpServletResponse review(MockHttpServletResponse read, String outcome, String key) throws Exception {
        return send(post(VERSIONS + id(read(read)) + "/reviews").header("If-Match", read.getHeader("ETag"))
                .header("Idempotency-Key", key), reviewBody(outcome));
    }

    private MockHttpServletResponse publish(MockHttpServletResponse read, String reviewId) throws Exception {
        return send(post(VERSIONS + id(read(read)) + "/publish").header("If-Match", read.getHeader("ETag")),
                json.createObjectNode().put("reviewId", reviewId).toString());
    }

    private MockHttpServletResponse retire(MockHttpServletResponse read) throws Exception {
        return send(post(VERSIONS + id(read(read)) + "/retire").header("If-Match", read.getHeader("ETag")), null);
    }

    private MockHttpServletResponse pin(JsonNode version) throws Exception {
        ObjectNode goal = (ObjectNode) json.readTree("""
                {"title": "Mục tiêu", "skillContext": null, "minutesPerSession": null}""");
        goal.putArray("criteria").addObject().put("criterionVersionId", id(version)).put("role", "target");
        return api.send(accounts.create(), post("/api/v1/goals").header("Idempotency-Key", "k"), goal.toString());
    }

    private MockHttpServletResponse send(MockHttpServletRequestBuilder request, String body) throws Exception {
        request.with(signedInAs(operator, "operator"));
        return body == null ? api.send(request) : api.send(request, body);
    }

    private List<String> versions(String query) throws Exception {
        return history(query).stream().map(this::id).toList();
    }

    private List<JsonNode> history(String query) throws Exception {
        List<JsonNode> items = new ArrayList<>();
        String cursor = "";
        do {
            JsonNode page = api.expectBody(send(get(HISTORY + query + cursor), null), 200, CONTRACT,
                    "CatalogVersionList");
            page.get("items").forEach(items::add);
            cursor = page.get("nextCursor").isNull() ? null : "&cursor=" + page.get("nextCursor").asString();
        } while (cursor != null);
        return items;
    }

    private List<String> publishedVersions() throws Exception {
        return api.listAll(accounts.create(), CRITERIA, CONTRACT, "PublishedCriterionList").stream()
                .filter(item -> item.get("code").asString().equals(code)).map(this::id).toList();
    }

    private ObjectNode content() {
        return (ObjectNode) json.readTree(TestCriteria.CONTENT);
    }

    private ObjectNode emptyContent() {
        return (ObjectNode) json.readTree("""
                {"title": "Bản nháp", "domain": null, "taskDepth": null, "goalContext": null, "conditions": [],
                 "optionalEnrichments": [], "acceptedEvidence": null, "inferenceLimits": null, "supportAnchors": null,
                 "examples": [], "prerequisites": [], "sources": [], "adaptationRationale": null}""");
    }

    private String createBody(ObjectNode content, String withCode) {
        ObjectNode body = json.createObjectNode().put("code", withCode).put("versionLabel", "0.1");
        body.set("content", content);
        return body.toString();
    }

    private String contentBody(ObjectNode content) {
        ObjectNode body = json.createObjectNode();
        body.set("content", content);
        return body.toString();
    }

    private String reviewBody(String outcome) {
        return ContractFixtures.read(CONTRACT).at("/scenarios/approve/request/body").toString()
                .replace("approved", outcome);
    }

    private String id(JsonNode version) {
        return version.get("criterionVersionId").asString();
    }

    private String reviewId(MockHttpServletResponse response) throws Exception {
        return read(response).at("/validReview/id").asString();
    }

    private JsonNode read(MockHttpServletResponse response) throws Exception {
        return json.readTree(response.getContentAsString());
    }

    private JsonNode expectVersion(MockHttpServletResponse response, int status, String state) throws Exception {
        JsonNode version = api.expectBody(response, status, CONTRACT, "CatalogVersion");
        assertThat(version.get("status").asString()).isEqualTo(state);
        assertThat(response.getHeader(HttpHeaders.ETAG)).startsWith("\"" + id(version) + "-");
        return version;
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String problemCode) throws Exception {
        return api.expectProblem(response, status, problemCode, CONTRACT);
    }
}
