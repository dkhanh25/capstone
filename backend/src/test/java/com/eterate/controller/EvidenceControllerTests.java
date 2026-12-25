package com.eterate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.request.CreateGoalRequest;
import com.eterate.service.GoalService;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.ContractFixtures;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class EvidenceControllerTests {

    private static final String CONTRACT = "uc02-evidence";
    private static final JsonNode SCENARIOS = ContractFixtures.read(CONTRACT).get("scenarios");

    @Autowired
    MockMvc mvc;

    @Autowired
    ApiClient api;

    @Autowired
    JsonMapper json;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    MutableClock clock;

    @Autowired
    TestAccounts accounts;

    @Autowired
    GoalService goals;

    private UUID owner;
    private UUID goalId;

    @BeforeEach
    void setUp() {
        clock.reset();
        owner = accounts.create();
        goalId = createGoal(owner, "goal");
    }

    @ParameterizedTest
    @ValueSource(strings = { "create", "createReportedOpinion", "createOpinionUnknownSource" })
    void fr04Ac01Fr11Ac01SavedEvidenceMatchesTheContractExample(String scenario) throws Exception {
        clock.advance(Duration.ofMinutes(10));

        JsonNode saved = expectEvidence(create("key", SCENARIOS.at("/" + scenario + "/request/body").toString()), 201);

        JsonNode expected = SCENARIOS.at("/" + scenario + "/response/body");
        assertThat(saved.get("sourceKind")).isEqualTo(expected.get("sourceKind"));
        assertThat(withoutId(saved.get("current"))).isEqualTo(withoutId(expected.get("current")));
    }

    @ParameterizedTest
    @ValueSource(strings = { "createEmptyText", "createBadReference" })
    void fr04Ac02RejectionMatchesTheContractExample(String scenario) throws Exception {
        MockHttpServletResponse response = create("key", SCENARIOS.at("/" + scenario + "/request/body").toString());

        JsonNode expected = SCENARIOS.at("/" + scenario + "/response/body");
        ObjectNode problem = (ObjectNode) expectProblem(response, 422, expected.get("code").asString());
        assertThat(problem.without("correlationId")).isEqualTo(((ObjectNode) expected).without("correlationId"));
        assertThat(listed("")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = { "project", "coursework", "practice", "note", "task_response", "reflection",
            "reported_opinion" })
    void fr11Ac02Fr11Ac03EachKindKeepsItsOwnLabel(String kind) throws Exception {
        JsonNode saved = expectEvidence(create("key", body(kind, "a", "text")), 201);

        assertThat(saved.get("sourceKind").asString()).isEqualTo(kind);
        assertThat(ids(listed("sourceKind=" + kind))).containsExactly(saved.get("id").asString());
        assertThat(listed("sourceKind=" + (kind.equals("note") ? "project" : "note"))).isEmpty();
    }

    @Test
    void fr04Ac03TextIsReturnedExactlyAsSubmitted() throws Exception {
        String text = "  if x:\r\n\treturn e\u0301 \uD83D\uDE00\n\n";

        JsonNode saved = expectEvidence(create("key", body("practice", "  Tên ", text)), 201);

        assertThat(saved.at("/current/title").asString()).isEqualTo("Tên");
        assertThat(saved.at("/current/text").asString()).isEqualTo(text);
        assertThat(revisions(saved, "").getFirst()).isEqualTo(saved.get("current"));
    }

    @Test
    void textLimitCountsCodePoints() throws Exception {
        String longest = "\uD83D\uDE00".repeat(20_000);

        JsonNode saved = expectEvidence(create("longest", body("note", "a", longest)), 201);
        assertThat(saved.at("/current/text").asString()).isEqualTo(longest);

        JsonNode problem = expectProblem(create("longer", body("note", "a", longest + "a")), 422, "invalid_input");
        assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo("#/text");
        assertThat(problem.at("/errors/0/detail").asString()).isEqualTo("must be at most 20000 characters");
    }

    @Test
    void fr04Ac06LinkIsStoredAsWrittenUpToItsLimit() throws Exception {
        String longest = "https://" + "a".repeat(2_040);

        JsonNode saved = expectEvidence(create("longest", with("referenceUrl", longest)), 201);
        assertThat(saved.at("/current/referenceUrl").asString()).isEqualTo(longest);

        expectProblem(create("longer", with("referenceUrl", longest + "a")), 422, "invalid_provenance");
    }

    @ParameterizedTest
    @ValueSource(strings = { "2026-12-21", "2024-02-29", "0001-01-01" })
    void dateIsKeptWhenItHasStartedSomewhere(String date) throws Exception {
        JsonNode saved = expectEvidence(create("key", with("observedAt", date)), 201);

        assertThat(saved.at("/current/observedAt").asString()).isEqualTo(date);
        assertThat(revisions(saved, "").getFirst().get("observedAt").asString()).isEqualTo(date);
    }

    @ParameterizedTest
    @ValueSource(strings = { "2026-12-22", "", " ", "2026-02-30", "17/12/2026", "2026-12-17T10:00:00Z",
            "+12026-12-17", "-0044-03-15" })
    void futureOrMalformedDateIsInvalidProvenance(String date) throws Exception {
        JsonNode problem = expectProblem(create("key", with("observedAt", date)), 422, "invalid_provenance");

        assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo("#/observedAt");
    }

    @ParameterizedTest
    @ValueSource(strings = { "http://example.test", "https://", "https://a b", "javascript:alert(1)", "",
            "https://a\\u0000b" })
    void otherLinksAreInvalidProvenance(String url) throws Exception {
        String body = with("referenceUrl", "URL").replace("URL", url);

        JsonNode problem = expectProblem(create("key", body), 422, "invalid_provenance");

        assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo("#/referenceUrl");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "title | \" \" | invalid_input | #/title",
            "title | null | invalid_input | #/title",
            "text | null | invalid_input | #/text",
            "text | \" \\n\\t\" | invalid_input | #/text",
            "text | \"a\\u0000b\" | invalid_input | #/text",
            "contribution | \"\" | invalid_input | #/contribution",
            "sourceKind | null | invalid_input | #/sourceKind",
            "sourceKind | \"code\" | invalid_input | -",
            "text | 5 | invalid_input | -",
            "extra | 5 | invalid_input | -",
            "sourceRef | \" \" | invalid_provenance | #/sourceRef",
            "observedAt | 20261217 | invalid_provenance | -",
            "observedAt | [2026,12,17] | invalid_provenance | -" })
    void invalidFieldIs422WithItsReason(String field, String value, String code, String pointer) throws Exception {
        ObjectNode body = (ObjectNode) json.readTree(body("practice", "a", "text"));
        body.set(field, json.readTree(value));

        JsonNode problem = expectProblem(create("key", body.toString()), 422, code);

        if (pointer != null) {
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        }
        assertThat(listed("")).isEmpty();
    }

    @Test
    void textWithHalfACharacterIs422() throws Exception {
        String body = body("practice", "a", "HALF").replace("HALF", "a\\ud800b");

        JsonNode problem = expectProblem(create("key", body), 422, "invalid_input");

        assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo("#/text");
    }

    @Test
    void sourceProblemsBesideAnotherProblemAreInvalidInput() throws Exception {
        ObjectNode body = (ObjectNode) json.readTree(with("observedAt", "2027-01-01"));
        body.put("referenceUrl", "x");
        assertThat(expectProblem(create("key", body.toString()), 422, "invalid_provenance").get("errors")).hasSize(2);

        body.put("title", " ");
        assertThat(expectProblem(create("key", body.toString()), 422, "invalid_input").get("errors")).hasSize(3);
    }

    @ParameterizedTest
    @ValueSource(strings = { "contribution", "sourceRef", "referenceUrl", "observedAt" })
    void nullableFieldMustStillBePresent(String field) throws Exception {
        ObjectNode body = (ObjectNode) json.readTree(body("practice", "a", "text"));
        body.remove(field);

        assertThat(create("key", body.toString()).getStatus()).isEqualTo(422);
    }

    @Test
    void brokenJsonOrKeyIs400() throws Exception {
        String valid = body("practice", "a", "text");

        expectProblem(create("key", "{"), 400, "invalid_request");
        expectProblem(create("bad key", valid), 400, "invalid_request");
        expectProblem(api.send(owner, post(evidencePath(goalId)), valid), 400, "invalid_request");
    }

    @Test
    void repeatedSubmitReturnsTheFirstResponseEvenAfterAnEdit() throws Exception {
        MockHttpServletResponse first = create("key", body("practice", "a", "text"));
        JsonNode saved = expectEvidence(first, 201);
        expectEvidence(update(saved, "{\"text\":\"new\"}"), 200);

        MockHttpServletResponse repeated = create("key", body("practice", " a ", "text"));

        assertThat(repeated.getStatus()).isEqualTo(201);
        assertThat(repeated.getContentAsString()).isEqualTo(first.getContentAsString());
        assertThat(repeated.getHeader(HttpHeaders.ETAG)).isEqualTo(first.getHeader(HttpHeaders.ETAG));
        assertThat(listed("")).hasSize(1);
    }

    @Test
    void sameKeyWithAnotherBodyOrGoalIs409() throws Exception {
        create("key", body("practice", "a", "text"));
        UUID otherGoal = createGoal(owner, "other");

        expectProblem(create("key", body("practice", "a", "text ")), 409, "idempotency_conflict");
        expectProblem(create(owner, otherGoal, "key", body("practice", "a", "text")), 409, "idempotency_conflict");
        assertThat(listed("")).hasSize(1);
    }

    @Test
    void simultaneousSubmitsSaveOneItem() throws Exception {
        List<MockHttpServletResponse> responses = Concurrently.run(8,
                () -> create("key", body("practice", "a", "text")));

        for (MockHttpServletResponse response : responses) {
            assertThat(response.getStatus()).isEqualTo(201);
            assertThat(response.getContentAsString()).isEqualTo(responses.getFirst().getContentAsString());
        }
        assertThat(listed("")).hasSize(1);
    }

    @Test
    void listShowsOnlyThisGoalNewestFirstWithoutText() throws Exception {
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            if (i != 2) {
                clock.advance(Duration.ofMinutes(1));
            }
            expected.addFirst(expectEvidence(create("key-" + i, body("note", "a" + i, "text")), 201)
                    .get("id").asString());
        }
        create(owner, createGoal(owner, "other"), "other", body("note", "b", "text"));

        assertThat(ids(listed("limit=2"))).containsExactlyElementsOf(expected);
        assertThat(ids(listed("limit=5"))).containsExactlyElementsOf(expected);
        JsonNode newest = listed("").getFirst();
        assertThat(newest.has("text")).isFalse();
        assertThat(newest.get("title").asString()).isEqualTo("a4");
        assertThat(newest.get("revisionNo").asInt()).isEqualTo(1);
    }

    @Test
    void evidenceIsNotInUseBeforeAnAssessmentUsesIt() throws Exception {
        create("key", body("practice", "a", "text"));

        assertThat(listed("inUse=true")).isEmpty();
        assertThat(listed("inUse=false")).hasSize(1);
        assertThat(listed("").getFirst().get("inUse").asBoolean()).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = { "sourceKind=code", "inUse=x", "limit=0", "limit=101", "cursor=x", "cursor=e30" })
    void invalidListQueryIs400(String query) throws Exception {
        expectProblem(api.send(owner, get(evidencePath(goalId) + "?" + query)), 400, "invalid_request");
    }

    @ParameterizedTest
    @ValueSource(strings = { "limit=0", "limit=101", "cursor=x", "cursor=e30" })
    void invalidRevisionQueryIs400(String query) throws Exception {
        JsonNode saved = expectEvidence(create("key", body("practice", "a", "text")), 201);

        expectProblem(api.send(owner, get(evidencePath(saved) + "/revisions?" + query)), 400, "invalid_request");
    }

    @Test
    void fr04Ac03Fr11Ac04EditAppendsARevisionAndKeepsOmittedFields() throws Exception {
        JsonNode before = expectEvidence(create("key", SCENARIOS.at("/create/request/body").toString()), 201);
        String other = expectEvidence(create("other", body("note", "b", "text")), 201).get("id").asString();
        clock.advance(Duration.ofMinutes(5));

        JsonNode after = expectEvidence(update(before, """
                {"text":" new\\n","contribution":null,"sourceRef":" Mentor ","observedAt":"2026-12-17"}"""), 200);

        assertThat(after.at("/current/revisionNo").asInt()).isEqualTo(2);
        assertThat(after.at("/current/text").asString()).isEqualTo(" new\n");
        assertThat(after.at("/current/contribution").isNull()).isTrue();
        assertThat(after.at("/current/sourceRef").asString()).isEqualTo("Mentor");
        assertThat(after.at("/current/observedAt").asString()).isEqualTo("2026-12-17");
        assertThat(after.at("/current/title")).isEqualTo(before.at("/current/title"));
        assertThat(after.at("/current/referenceUrl")).isEqualTo(before.at("/current/referenceUrl"));
        assertThat(after.at("/current/createdAt").asString()).isEqualTo("2026-12-20T10:05:00Z");
        assertThat(after.get("sourceKind")).isEqualTo(before.get("sourceKind"));
        assertThat(after.get("etag")).isNotEqualTo(before.get("etag"));
        assertThat(revisions(before, "limit=1")).containsExactly(after.get("current"), before.get("current"));
        assertThat(ids(listed(""))).containsExactly(before.get("id").asString(), other);
        assertThat(listed("").getFirst().get("etag")).isEqualTo(after.get("etag"));
        assertThat(listed("").getFirst().get("revisionId")).isEqualTo(after.at("/current/revisionId"));

        JsonNode cleared = expectEvidence(update(after, "{\"referenceUrl\":null,\"observedAt\":null}"), 200);
        assertThat(cleared.at("/current/referenceUrl").isNull()).isTrue();
        assertThat(cleared.at("/current/observedAt").isNull()).isTrue();
        assertThat(cleared.at("/current/sourceRef").asString()).isEqualTo("Mentor");
    }

    @Test
    void revisionPageNamesTheCurrentRevision() throws Exception {
        JsonNode first = expectEvidence(create("key", body("practice", "a", "one")), 201);
        JsonNode second = expectEvidence(update(first, "{\"text\":\"two\"}"), 200);

        JsonNode page = api.expectBody(api.send(owner, get(evidencePath(first) + "/revisions?limit=1")), 200,
                CONTRACT, "EvidenceRevisionList");
        JsonNode next = api.expectBody(api.send(owner, get(evidencePath(first) + "/revisions?limit=1")
                .param("cursor", page.get("nextCursor").asString())), 200, CONTRACT, "EvidenceRevisionList");

        for (JsonNode part : List.of(page, next)) {
            assertThat(part.get("id")).isEqualTo(first.get("id"));
            assertThat(part.get("etag")).isEqualTo(second.get("etag"));
            assertThat(part.get("currentRevisionId")).isEqualTo(second.at("/current/revisionId"));
        }
        assertThat(page.at("/items/0")).isEqualTo(second.get("current"));
        assertThat(next.at("/items/0")).isEqualTo(first.get("current"));
        assertThat(next.get("nextCursor").isNull()).isTrue();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "{} | invalid_input | -",
            "{\"title\":null} | invalid_input | #/title",
            "{\"text\":null} | invalid_input | #/text",
            "{\"text\":\" \"} | invalid_input | #/text",
            "{\"contribution\":\"\"} | invalid_input | #/contribution",
            "{\"sourceKind\":\"note\"} | invalid_input | -",
            "{\"sourceRef\":\"\"} | invalid_provenance | #/sourceRef",
            "{\"referenceUrl\":\"x\"} | invalid_provenance | #/referenceUrl",
            "{\"observedAt\":\"2027-01-01\"} | invalid_provenance | #/observedAt",
            "{\"referenceUrl\":5} | invalid_provenance | -",
            "{\"title\":\"\",\"observedAt\":\"\"} | invalid_input | -" })
    void invalidEditIs422AndWritesNothing(String body, String code, String pointer) throws Exception {
        JsonNode saved = expectEvidence(create("key", body("practice", "a", "text")), 201);

        JsonNode problem = expectProblem(update(saved, body), 422, code);

        if (pointer != null) {
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        }
        assertThat(revisions(saved, "")).containsExactly(saved.get("current"));
    }

    @Test
    void outdatedTagIs412AndMissingOrMalformedTagIs400() throws Exception {
        JsonNode saved = expectEvidence(create("key", body("practice", "a", "text")), 201);
        expectEvidence(update(saved, "{\"text\":\"b\"}"), 200);

        expectProblem(update(saved, "{\"text\":\"c\"}"), 412, "stale_revision");
        expectProblem(api.send(owner, patch(evidencePath(saved)), "{\"text\":\"c\"}"), 400, "invalid_request");
        expectProblem(api.send(owner, patch(evidencePath(saved)).header(HttpHeaders.IF_MATCH, "e1"),
                "{\"text\":\"c\"}"), 400, "invalid_request");
        assertThat(revisions(saved, "")).hasSize(2);
    }

    @Test
    void twoTabsWithOneTagSaveOneEdit() throws Exception {
        JsonNode saved = expectEvidence(create("key", body("practice", "a", "text")), 201);

        List<MockHttpServletResponse> responses = Concurrently.run(2, () -> update(saved, "{\"text\":\"b\"}"));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(200, 412);
        assertThat(revisions(saved, "")).hasSize(2);
    }

    @Test
    void foreignUnknownAndMalformedIdsLookTheSame() throws Exception {
        JsonNode saved = expectEvidence(create("key", body("practice", "a", "text")), 201);
        UUID otherOwner = accounts.create();
        List<String> bodies = new ArrayList<>();

        for (String goal : List.of(goalId.toString(), UUID.randomUUID().toString(), "g1")) {
            String path = "/api/v1/goals/" + goal + "/evidence";
            bodies.add(notFoundBody(api.send(otherOwner, get(path))));
            bodies.add(notFoundBody(api.send(otherOwner, post(path).header(ApiHeaders.IDEMPOTENCY_KEY, "key"),
                    body("practice", "a", "text"))));
        }
        for (String id : List.of(saved.get("id").asString(), UUID.randomUUID().toString(), "e1")) {
            String path = "/api/v1/evidence/" + id;
            bodies.add(notFoundBody(api.send(otherOwner, get(path + "/revisions"))));
            bodies.add(notFoundBody(api.send(otherOwner, patch(path)
                    .header(HttpHeaders.IF_MATCH, saved.get("etag").asString()), "{\"text\":\"b\"}")));
        }

        assertThat(bodies).hasSize(12).containsOnly(bodies.getFirst());
        assertThat(revisions(saved, "")).hasSize(1);
    }

    @Test
    void goalListCountsItsEvidenceAndTheGoalItselfStaysUnchanged() throws Exception {
        UUID emptyGoal = createGoal(owner, "empty");
        String tag = goals.get(owner, goalId).etag();
        create("first", body("practice", "a", "text"));
        create("second", body("reflection", "b", "text"));

        List<JsonNode> items = api.listAll(owner, "/api/v1/goals", "uc01-goals", "GoalList");

        assertThat(items).extracting(goal -> goal.get("id").asString() + ":" + goal.get("evidenceCount").asInt())
                .containsExactlyInAnyOrder(goalId + ":2", emptyGoal + ":0");
        assertThat(goals.get(owner, goalId).etag()).isEqualTo(tag);
    }

    @Test
    void databaseRejectsALinkToAnotherOwnersGoal() throws Exception {
        JsonNode saved = expectEvidence(create("key", body("practice", "a", "text")), 201);
        UUID otherOwner = accounts.create();
        UUID otherGoal = createGoal(otherOwner, "goal");

        for (UUID linkOwner : List.of(owner, otherOwner)) {
            assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.sql("""
                    insert into goal_evidence (owner_id, goal_id, evidence_id)
                    values (:owner, :goal, cast(:evidence as uuid))""")
                    .param("owner", linkOwner).param("goal", otherGoal)
                    .param("evidence", saved.get("id").asString()).update());
        }
    }

    @Test
    void sessionIsRequired() throws Exception {
        expectProblem(mvc.perform(get(evidencePath(goalId))).andReturn().getResponse(), 401,
                "authentication_required");
    }

    private UUID createGoal(UUID user, String key) {
        return goals.create(user, key, new CreateGoalRequest("Kiểm thử", null, null, List.of())).goal().id();
    }

    private String body(String sourceKind, String title, String text) {
        ObjectNode body = json.createObjectNode();
        body.put("sourceKind", sourceKind).put("title", title).put("text", text);
        return body.putNull("contribution").putNull("sourceRef").putNull("referenceUrl").putNull("observedAt")
                .toString();
    }

    private String with(String field, String value) {
        return ((ObjectNode) json.readTree(body("practice", "a", "text"))).put(field, value).toString();
    }

    private String evidencePath(UUID goal) {
        return "/api/v1/goals/" + goal + "/evidence";
    }

    private String evidencePath(JsonNode evidence) {
        return "/api/v1/evidence/" + evidence.get("id").asString();
    }

    private MockHttpServletResponse create(String key, String body) throws Exception {
        return create(owner, goalId, key, body);
    }

    private MockHttpServletResponse create(UUID user, UUID goal, String key, String body) throws Exception {
        return api.send(user, post(evidencePath(goal)).header(ApiHeaders.IDEMPOTENCY_KEY, key), body);
    }

    private MockHttpServletResponse update(JsonNode evidence, String body) throws Exception {
        return api.send(owner, patch(evidencePath(evidence))
                .header(HttpHeaders.IF_MATCH, evidence.get("etag").asString()), body);
    }

    private List<JsonNode> listed(String query) throws Exception {
        return api.listAll(owner, evidencePath(goalId) + "?" + query, CONTRACT, "EvidenceList");
    }

    private List<JsonNode> revisions(JsonNode evidence, String query) throws Exception {
        return api.listAll(owner, evidencePath(evidence) + "/revisions?" + query, CONTRACT, "EvidenceRevisionList");
    }

    private List<String> ids(List<JsonNode> items) {
        return items.stream().map(item -> item.get("id").asString()).toList();
    }

    private ObjectNode withoutId(JsonNode revision) {
        return ((ObjectNode) revision).deepCopy().without("revisionId");
    }

    private JsonNode expectEvidence(MockHttpServletResponse response, int status) throws Exception {
        JsonNode evidence = api.expectBody(response, status, CONTRACT, "Evidence");
        assertThat(response.getHeader(HttpHeaders.ETAG)).isEqualTo(evidence.get("etag").asString());
        return evidence;
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, CONTRACT);
    }

    private String notFoundBody(MockHttpServletResponse response) throws Exception {
        return api.notFoundBody(response, CONTRACT);
    }
}
