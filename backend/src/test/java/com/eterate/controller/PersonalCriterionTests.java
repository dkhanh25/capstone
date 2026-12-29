package com.eterate.controller;

import static com.eterate.support.TestUsers.signedInAs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.ContractFixtures;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestAssessments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class PersonalCriterionTests {

    private static final String CONTRACT = "uc11-personal-criteria";
    private static final String PATH = "/api/v1/personal-criteria";
    private static final String CATALOG = "/api/v1/catalog/";

    @Autowired
    ApiClient api;

    @Autowired
    JsonMapper json;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestAssessments assessments;

    @Autowired
    MutableClock clock;

    private UUID owner;

    @BeforeEach
    void setUp() {
        clock.reset();
        owner = accounts.create();
    }

    @Test
    void fr12Ac01OwnerCreatesACriterionAndLinksItToAGoal() throws Exception {
        JsonNode created = create("Phản hồi đầu vào sai");

        JsonNode expected = ContractFixtures.read(CONTRACT).at("/scenarios/create/response/body");
        for (String field : List.of("versionNo", "scope", "title", "conditions", "sources")) {
            assertThat(created.get(field)).as(field).isEqualTo(expected.get(field));
        }
        assertThat(created.get("createdAt").asString()).isEqualTo(clock.instant().toString());
        JsonNode pin = api.expectBody(pin(owner, created), 201, "uc01-goals", "Goal").at("/criteria/0");
        assertThat(pin.get("scope").asString()).isEqualTo("personal");
        assertThat(pin.get("criterionId")).isEqualTo(created.get("id"));
        assertThat(pin.get("title")).isEqualTo(created.get("title"));
        assertThat(pin.get("versionLabel").asString()).isEqualTo("1");
        assertThat(pin.get("selectable").asBoolean()).isTrue();
    }

    @Test
    void fr12Ac02PersonalCriterionNeverReachesTheSharedCatalog() throws Exception {
        JsonNode created = create("Riêng của tôi");
        String versionId = created.get("versionId").asString();
        String criterionId = created.get("id").asString();
        UUID operator = accounts.create();

        assertThat(created.get("sources")).isEmpty();
        assertThat(api.listAll(owner, CATALOG + "criteria", "uc07-catalog", "PublishedCriterionList"))
                .noneMatch(item -> item.get("criterionId").asString().equals(criterionId));
        JsonNode page = api.expectBody(asOperator(operator, get(CATALOG + "versions?criterionId=" + criterionId), null),
                200, "uc07-catalog", "CatalogVersionList");
        assertThat(page.get("items")).isEmpty();
        api.expectProblem(asOperator(operator, get(CATALOG + "versions?status=personal"), null), 400,
                "invalid_request", "uc07-catalog");
        String content = ContractFixtures.read("uc07-catalog").at("/setup/draft/content").toString();
        List<MockHttpServletResponse> attempts = List.of(
                asOperator(operator, get(CATALOG + "versions/" + versionId), null),
                asOperator(operator, patch(CATALOG + "versions/" + versionId), "{\"content\":" + content + "}"),
                asOperator(operator, post(CATALOG + "versions/" + versionId + "/reviews"), """
                        {"outcome": "approved", "reviewerRole": "Người vận hành", "note": "Đạt"}"""),
                asOperator(operator, post(CATALOG + "versions/" + versionId + "/publish"), "{\"reviewId\": \"cr9\"}"),
                asOperator(operator, post(CATALOG + "versions/" + versionId + "/retire"), null),
                asOperator(operator, post(CATALOG + "criteria/" + criterionId + "/versions"),
                        "{\"versionLabel\": \"9\", \"content\":" + content + "}"));
        for (MockHttpServletResponse attempt : attempts) {
            api.expectProblem(attempt, 404, "resource_not_found", "uc07-catalog");
        }
    }

    @Test
    void fr12Ac04NewVersionKeepsTheOldOneAndTheGoalStaysPinned() throws Exception {
        JsonNode first = create("Bản đầu");
        String goal = api.expectBody(pin(owner, first), 201, "uc01-goals", "Goal").get("id").asString();

        JsonNode second = expectVersion(append(first, body("Bản sau", "Điều kiện một.", "Điều kiện hai.")));

        assertThat(second.get("versionNo").asInt()).isEqualTo(2);
        assertThat(second.at("/conditions").findValuesAsString("ref")).containsExactly("R1", "R2");
        assertThat(versionsOf(first)).containsExactly(second, first);
        JsonNode read = api.expectBody(api.send(owner, get("/api/v1/goals/" + goal)), 200, "uc01-goals", "Goal");
        assertThat(read.at("/criteria/0/criterionVersionId")).isEqualTo(first.get("versionId"));
        assertThat(read.at("/criteria/0/title").asString()).isEqualTo("Bản đầu");
        expectProblem(append(first, body("Bản khác", "Điều kiện.")), 409, "criterion_changed");
    }

    @Test
    void onlyOneOfTwoSimultaneousVersionsIsSaved() throws Exception {
        JsonNode first = create("Bản đầu");

        List<MockHttpServletResponse> responses = Concurrently.run(3,
                () -> append(first, body("Bản sau", "Điều kiện.")));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(201, 409, 409);
        assertThat(versionsOf(first)).hasSize(2);
    }

    @Test
    void fr12Ac05ArchivingStopsNewSelectionButKeepsExistingPins() throws Exception {
        JsonNode created = create("Sẽ lưu trữ");
        MockHttpServletResponse saved = pin(owner, created);
        String goal = api.expectBody(saved, 201, "uc01-goals", "Goal").get("id").asString();

        JsonNode archived = expectCriterion(archive(owner, created));

        assertThat(archived.get("state").asString()).isEqualTo("archived");
        assertThat(archived.get("archivedAt").asString()).isEqualTo(clock.instant().toString());
        assertThat(archived.get("latestVersion")).isEqualTo(created);
        api.expectProblem(pin(owner, created), 409, "criterion_retired", "uc01-goals");
        expectProblem(append(created, body("Bản sau", "Điều kiện.")), 409, "invalid_transition");
        JsonNode renamed = api.expectBody(api.send(owner, patch("/api/v1/goals/" + goal)
                .header(HttpHeaders.IF_MATCH, saved.getHeader(HttpHeaders.ETAG)), "{\"title\": \"Tên mới\"}"), 200,
                "uc01-goals", "Goal");
        assertThat(renamed.at("/criteria/0/criterionVersionId")).isEqualTo(created.get("versionId"));
        assertThat(renamed.at("/criteria/0/selectable").asBoolean()).isFalse();
        assertThat(versionsOf(created)).containsExactly(created);
    }

    @Test
    void archivingAgainKeepsTheFirstDate() throws Exception {
        JsonNode created = create("Sẽ lưu trữ");
        JsonNode first = expectCriterion(archive(owner, created));
        clock.advance(Duration.ofDays(1));

        assertThat(expectCriterion(archive(owner, created))).isEqualTo(first);
    }

    @Test
    void listShowsTheLatestVersionMostRecentlyRevisedFirst() throws Exception {
        JsonNode oldest = create("Một");
        JsonNode archived = create("Hai");
        JsonNode newest = create("Ba");
        JsonNode revised = expectVersion(append(oldest, body("Một, bản mới", "Điều kiện.")));
        archive(owner, archived);
        UUID other = accounts.create();

        assertThat(list("?limit=1")).extracting(item -> item.get("latestVersion"))
                .containsExactly(revised, newest, archived);
        assertThat(list("?state=active")).extracting(item -> item.get("id"))
                .containsExactly(oldest.get("id"), newest.get("id"));
        assertThat(list("?state=archived")).extracting(item -> item.get("id")).containsExactly(archived.get("id"));
        assertThat(api.listAll(other, PATH, CONTRACT, "PersonalCriterionList")).isEmpty();
    }

    @Test
    void anotherLearnerCannotReadChangeOrUseIt() throws Exception {
        JsonNode created = create("Riêng tư");
        UUID stranger = accounts.create();
        String path = PATH + "/" + created.get("id").asString();
        String unknown = PATH + "/" + UUID.randomUUID();

        String expected = api.notFoundBody(api.send(stranger, get(unknown + "/versions")), CONTRACT);
        assertThat(api.notFoundBody(api.send(stranger, get(path + "/versions")), CONTRACT)).isEqualTo(expected);
        assertThat(api.notFoundBody(archive(stranger, created), CONTRACT)).isEqualTo(expected);
        assertThat(api.notFoundBody(append(stranger, created, body("Khác", "Điều kiện."), "k"), CONTRACT))
                .isEqualTo(expected);
        assertThat(api.notFoundBody(pin(stranger, created), "uc01-goals")).isEqualTo(expected);
        GoalSnapshot goal = assessments.createGoal(stranger);
        UUID evidence = assessments.createEvidence(stranger, goal, "Nội dung").current().revisionId();
        String run = """
                {"taskKind": "assessment", "goalRevisionId": "%s", "evidenceRevisionIds": ["%s"],
                 "criterionVersionIds": ["%s"], "mappingDecisionIds": []}""".formatted(goal.goal().revisionId(),
                evidence, created.get("versionId").asString());
        assertThat(api.notFoundBody(api.send(stranger, post("/api/v1/goals/" + goal.goal().id() + "/inference-runs")
                .header(ApiHeaders.IDEMPOTENCY_KEY, "k"), run), "assessment")).isEqualTo(expected);
        assertThat(versionsOf(created)).containsExactly(created);
    }

    @Test
    void retryReturnsTheFirstAnswerAndAnotherBodyIsAConflict() throws Exception {
        String body = body("  Một  ", " Điều kiện. ");
        JsonNode created = expectVersion(submit(owner, PATH, body, "k-1"));

        assertThat(created.get("title").asString()).isEqualTo("Một");
        assertThat(created.at("/conditions/0/text").asString()).isEqualTo("Điều kiện.");
        assertThat(expectVersion(submit(owner, PATH, body("Một", "Điều kiện."), "k-1"))).isEqualTo(created);
        expectProblem(submit(owner, PATH, body("Hai", "Điều kiện."), "k-1"), 409, "idempotency_conflict");
        assertThat(list("")).hasSize(1);

        JsonNode second = expectVersion(append(owner, created, body("Hai", "Điều kiện."), "k-2"));
        archive(owner, created);
        assertThat(expectVersion(append(owner, created, body("Hai", "Điều kiện."), "k-2"))).isEqualTo(second);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "title | null | #/title",
            "title | \" \" | #/title",
            "conditions | null | #/conditions",
            "conditions | [] | #/conditions",
            "conditions | [\"a\", \" \"] | #/conditions/1",
            "conditions | [\"1\",\"2\",\"3\",\"4\",\"5\",\"6\",\"7\",\"8\",\"9\",\"10\",\"11\"] | #/conditions",
            "sources | null | #/sources",
            "sources | [\"\"] | #/sources/0",
            "level | \"D1\" | -" })
    void invalidContentIs422(String field, String value, String pointer) throws Exception {
        ObjectNode body = (ObjectNode) json.readTree(body("Một", "Điều kiện."));
        body.set(field, json.readTree(value));

        JsonNode problem = expectProblem(submit(owner, PATH, body.toString(), "k"), 422, "invalid_criterion");

        if (pointer != null) {
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        }
        assertThat(list("")).isEmpty();
    }

    @Test
    void textOverItsLimitIs422() throws Exception {
        expectVersion(submit(owner, PATH, body("a".repeat(200), "\uD83D\uDE00".repeat(1000)), "k-1"));
        expectProblem(submit(owner, PATH, body("a".repeat(201), "b"), "k-2"), 422, "invalid_criterion");
        expectProblem(submit(owner, PATH, body("a", "b".repeat(1001)), "k-3"), 422, "invalid_criterion");
    }

    @ParameterizedTest
    @ValueSource(strings = { "?limit=0", "?limit=101", "?cursor=x", "?state=retired" })
    void invalidListQueryIs400(String query) throws Exception {
        expectProblem(api.send(owner, get(PATH + query)), 400, "invalid_request");
    }

    @Test
    void sessionIsRequired() throws Exception {
        expectProblem(api.send(get(PATH)), 401, "authentication_required");
        expectProblem(api.send(post(PATH), body("Một", "Điều kiện.")), 401, "authentication_required");
        expectProblem(api.send(post(PATH + "/" + UUID.randomUUID() + "/archive")), 401, "authentication_required");
    }

    private JsonNode create(String title) throws Exception {
        String condition = ContractFixtures.read(CONTRACT).at("/scenarios/create/request/body/conditions/0").asString();
        return expectVersion(submit(owner, PATH, body(title, condition), UUID.randomUUID().toString()));
    }

    private MockHttpServletResponse append(JsonNode latest, String body) throws Exception {
        return append(owner, latest, body, UUID.randomUUID().toString());
    }

    private MockHttpServletResponse append(UUID user, JsonNode latest, String body, String key) throws Exception {
        ObjectNode request = (ObjectNode) json.readTree(body);
        request.set("expectedVersionId", latest.get("versionId"));
        return submit(user, PATH + "/" + latest.get("id").asString() + "/versions", request.toString(), key);
    }

    private MockHttpServletResponse archive(UUID user, JsonNode criterion) throws Exception {
        return api.send(user, post(PATH + "/" + criterion.get("id").asString() + "/archive"));
    }

    private MockHttpServletResponse pin(UUID user, JsonNode version) throws Exception {
        ObjectNode goal = json.createObjectNode().put("title", "Mục tiêu").put("skillContext", (String) null)
                .put("minutesPerSession", (Integer) null);
        goal.putArray("criteria").addObject().put("criterionVersionId", version.get("versionId").asString())
                .put("role", "target");
        return submit(user, "/api/v1/goals", goal.toString(), UUID.randomUUID().toString());
    }

    private MockHttpServletResponse submit(UUID user, String path, String body, String key) throws Exception {
        return api.send(user, post(path).header(ApiHeaders.IDEMPOTENCY_KEY, key), body);
    }

    private MockHttpServletResponse asOperator(UUID operator, MockHttpServletRequestBuilder request, String body)
            throws Exception {
        request.with(signedInAs(operator, "operator")).header(HttpHeaders.IF_MATCH, "\"x-1\"")
                .header(ApiHeaders.IDEMPOTENCY_KEY, UUID.randomUUID().toString());
        return body == null ? api.send(request) : api.send(request, body);
    }

    private String body(String title, String... conditions) {
        ObjectNode body = json.createObjectNode().put("title", title);
        List.of(conditions).forEach(body.putArray("conditions")::add);
        body.putArray("sources");
        return body.toString();
    }

    private List<JsonNode> list(String query) throws Exception {
        return api.listAll(owner, PATH + query, CONTRACT, "PersonalCriterionList");
    }

    private List<JsonNode> versionsOf(JsonNode criterion) throws Exception {
        return api.listAll(owner, PATH + "/" + criterion.get("id").asString() + "/versions?limit=1", CONTRACT,
                "PersonalCriterionVersionList");
    }

    private JsonNode expectVersion(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 201, CONTRACT, "PersonalCriterionVersion");
    }

    private JsonNode expectCriterion(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 200, CONTRACT, "PersonalCriterion");
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, CONTRACT);
    }
}
