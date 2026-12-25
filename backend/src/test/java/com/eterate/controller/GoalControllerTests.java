package com.eterate.controller;

import static com.eterate.support.TestUsers.signedInAs;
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
import com.eterate.support.Concurrently;
import com.eterate.support.ContractSchemas;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestCriteria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class GoalControllerTests {

    private static final String GOALS = "/api/v1/goals";

    @Autowired
    MockMvc mvc;

    @Autowired
    JsonMapper json;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    MutableClock clock;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestCriteria criteria;

    private UUID owner;
    private UUID versionId;

    @BeforeEach
    void setUp() {
        clock.reset();
        owner = accounts.create();
        versionId = criteria.createPublishedVersion();
    }

    @Test
    void fr02Ac01GoalIsCreatedWithItsCriteriaAndContext() throws Exception {
        MockHttpServletResponse response = create("key", goalBody("  Cải thiện kiểm thử ", pin(versionId, "target")));

        JsonNode goal = expectGoal(response, 201);
        assertThat(response.getHeader(HttpHeaders.LOCATION)).isEqualTo(GOALS + "/" + goal.get("id").asString());
        assertThat(goal.get("title").asString()).isEqualTo("Cải thiện kiểm thử");
        assertThat(goal.get("skillContext").asString()).isEqualTo("API");
        assertThat(goal.get("minutesPerSession").asInt()).isEqualTo(15);
        assertThat(goal.get("state").asString()).isEqualTo("active");
        assertThat(goal.get("revisionNo").asInt()).isEqualTo(1);
        assertThat(goal.at("/criteria/0/criterionVersionId").asString()).isEqualTo(versionId.toString());
        assertThat(goal.at("/criteria/0/role").asString()).isEqualTo("target");
        assertThat(goal.at("/criteria/0/scope").asString()).isEqualTo("shared");
        assertThat(goal.at("/criteria/0/selectable").asBoolean()).isTrue();
        assertThat(goal.get("createdAt")).isEqualTo(goal.get("updatedAt"));
        assertSameGoal(read(goal), response);
    }

    @Test
    void fr02Ac05GoalWithoutCriteriaOrContextIsKept() throws Exception {
        JsonNode goal = expectGoal(create("key", """
                {"title":"Thiết kế REST API","skillContext":null,"minutesPerSession":null,"criteria":[]}"""), 201);

        assertThat(goal.get("skillContext").isNull()).isTrue();
        assertThat(goal.get("minutesPerSession").isNull()).isTrue();
        assertThat(goal.get("criteria").size()).isZero();
    }

    @Test
    void repeatedSubmitReturnsTheFirstResponseEvenAfterAnEdit() throws Exception {
        UUID other = criteria.createPublishedVersion();
        MockHttpServletResponse first = create("key", goalBody("a", pin(versionId, "target"), pin(other, "target")));
        JsonNode goal = expectGoal(first, 201);
        expectGoal(update(goal, tag(first), "{\"title\":\"b\"}"), 200);

        MockHttpServletResponse repeated = create("key",
                goalBody(" a ", pin(other, "target"), pin(versionId, "target")));

        assertSameGoal(repeated, first);
        assertThat(repeated.getStatus()).isEqualTo(201);
        assertThat(repeated.getHeader(HttpHeaders.LOCATION)).isEqualTo(first.getHeader(HttpHeaders.LOCATION));
        assertThat(repeated.getHeader(ApiHeaders.CORRELATION_ID))
                .isNotEqualTo(first.getHeader(ApiHeaders.CORRELATION_ID));
        assertThat(goalIds("")).hasSize(1);
    }

    @Test
    void sameKeyWithAnotherGoalIs409() throws Exception {
        create("key", goalBody("a"));

        expectProblem(create("key", goalBody("b")), 409, "idempotency_conflict");
    }

    @Test
    void simultaneousSubmitsCreateOneGoal() throws Exception {
        List<MockHttpServletResponse> responses = Concurrently.run(8, () -> create("key", goalBody("a")));

        for (MockHttpServletResponse response : responses) {
            assertThat(response.getStatus()).isEqualTo(201);
            assertSameGoal(response, responses.getFirst());
        }
        assertThat(goalIds("")).hasSize(1);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "{\"title\":\" \",\"skillContext\":null,\"minutesPerSession\":null,\"criteria\":[]} | #/title",
            "{\"title\":null,\"skillContext\":null,\"minutesPerSession\":null,\"criteria\":[]} | #/title",
            "{\"title\":\"a\\u0000b\",\"skillContext\":null,\"minutesPerSession\":null,\"criteria\":[]} | #/title",
            "{\"title\":\"a\",\"skillContext\":\"\",\"minutesPerSession\":null,\"criteria\":[]} | #/skillContext",
            "{\"title\":\"a\",\"skillContext\":null,\"minutesPerSession\":0,\"criteria\":[]} | #/minutesPerSession",
            "{\"title\":\"a\",\"skillContext\":null,\"minutesPerSession\":null,\"criteria\":null} | #/criteria",
            "{\"title\":\"a\",\"skillContext\":null,\"minutesPerSession\":null,\"criteria\":[null]} | #/criteria/0",
            "{\"title\":\"a\",\"skillContext\":null,\"minutesPerSession\":null,\"criteria\":[{\"role\":\"target\"}]} | #/criteria/0/criterionVersionId",
            "{\"title\":\"a\",\"skillContext\":null,\"minutesPerSession\":1.5,\"criteria\":[]} | -",
            "{\"title\":\"a\",\"minutesPerSession\":null,\"criteria\":[]} | -",
            "{\"title\":\"a\",\"skillContext\":null,\"minutesPerSession\":null,\"criteria\":[],\"state\":\"closed\"} | -" })
    void invalidGoalIs422(String body, String pointer) throws Exception {
        JsonNode problem = expectProblem(create("key", body), 422, "invalid_goal");

        if (pointer != null) {
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        }
        assertThat(goalIds("")).isEmpty();
    }

    @Test
    void unknownOrDraftCriterionIs404() throws Exception {
        UUID draft = criteria.createVersion(criteria.createCriterion("D-" + versionId), 1, "draft");

        expectProblem(create("key", goalBody("a", pin(UUID.randomUUID(), "target"))), 404, "resource_not_found");
        expectProblem(create("key", goalBody("a", pin(draft, "target"))), 404, "resource_not_found");
    }

    @Test
    void fr03Ac03RetiredCriterionCannotBeSelectedAnew() throws Exception {
        criteria.retire(versionId);

        expectProblem(create("key", goalBody("a", pin(versionId, "target"))), 409, "criterion_retired");
        assertThat(goalIds("")).isEmpty();
        expectGoal(create("key", goalBody("a")), 201);
    }

    @Test
    void oneCriterionCanOnlyBePinnedOnce() throws Exception {
        UUID criterionId = criteria.createCriterion("R-" + versionId);
        UUID first = criteria.createVersion(criterionId, 1, "published");
        UUID second = criteria.createVersion(criterionId, 2, "published");

        for (UUID repeated : List.of(first, second)) {
            JsonNode problem = expectProblem(create("key",
                    goalBody("a", pin(first, "target"), pin(repeated, "exploration"))), 422, "invalid_goal");
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo("#/criteria/1");
        }
    }

    @Test
    void fr02Ac02OwnerSeesOnlyTheirGoalsNewestFirst() throws Exception {
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            if (i != 2) {
                clock.advance(Duration.ofMinutes(1));
            }
            expected.addFirst(expectGoal(create("key-" + i, goalBody("goal " + i)), 201).get("id").asString());
        }
        UUID otherOwner = accounts.create();
        send(otherOwner, post(GOALS).header(ApiHeaders.IDEMPOTENCY_KEY, "key"), goalBody("other"));

        assertThat(goalIds("limit=2")).containsExactlyElementsOf(expected);
        assertThat(goalIds("limit=5")).containsExactlyElementsOf(expected);
    }

    @Test
    void goalsCanBeFilteredByState() throws Exception {
        MockHttpServletResponse paused = create("paused", goalBody("a"));
        JsonNode goal = expectGoal(paused, 201);
        String active = expectGoal(create("active", goalBody("b")), 201).get("id").asString();
        expectGoal(transition(goal, tag(paused), "pause"), 200);

        assertThat(goalIds("state=paused")).containsExactly(goal.get("id").asString());
        assertThat(goalIds("state=active")).containsExactly(active);
        assertThat(goalIds("state=closed")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = { "state=unknown", "limit=0", "limit=101", "cursor=x" })
    void invalidQueryIs400(String query) throws Exception {
        expectProblem(send(owner, get(GOALS + "?" + query)), 400, "invalid_request");
    }

    @Test
    void foreignUnknownAndMalformedGoalsLookTheSame() throws Exception {
        MockHttpServletResponse created = create("key", goalBody("a"));
        String id = expectGoal(created, 201).get("id").asString();
        UUID otherOwner = accounts.create();
        List<String> bodies = new ArrayList<>();

        for (String target : List.of(id, UUID.randomUUID().toString(), "g1")) {
            String path = GOALS + "/" + target;
            bodies.add(notFoundBody(send(otherOwner, get(path))));
            bodies.add(notFoundBody(send(otherOwner, patch(path).header(HttpHeaders.IF_MATCH, tag(created)),
                    "{\"title\":\"b\"}")));
            bodies.add(notFoundBody(send(otherOwner, post(path + "/transitions")
                    .header(HttpHeaders.IF_MATCH, tag(created)), "{\"event\":\"pause\"}")));
        }

        assertThat(bodies).hasSize(9).containsOnly(bodies.getFirst());
    }

    @Test
    void fr02Ac03EditAppendsARevisionAndKeepsOmittedFields() throws Exception {
        MockHttpServletResponse created = create("key", goalBody("a", pin(versionId, "target")));
        JsonNode before = expectGoal(created, 201);
        clock.advance(Duration.ofMinutes(5));

        MockHttpServletResponse updated = update(before, tag(created), "{\"skillContext\":null}");

        JsonNode after = expectGoal(updated, 200);
        assertThat(after.get("skillContext").isNull()).isTrue();
        assertThat(after.get("title")).isEqualTo(before.get("title"));
        assertThat(after.get("minutesPerSession")).isEqualTo(before.get("minutesPerSession"));
        assertThat(after.get("criteria")).isEqualTo(before.get("criteria"));
        assertThat(after.get("revisionNo").asInt()).isEqualTo(2);
        assertThat(after.get("updatedAt").asString()).isEqualTo("2026-12-20T10:05:00Z");
        assertThat(after.get("createdAt")).isEqualTo(before.get("createdAt"));
        assertThat(tag(updated)).isNotEqualTo(tag(created));
        assertThat(savedRevisions(before)).containsExactly("1:a:API:15:1", "2:a:null:15:1");
        assertSameGoal(read(before), updated);
    }

    @Test
    void fr02Ac06AvailabilityCanChangeAlone() throws Exception {
        MockHttpServletResponse created = create("key", goalBody("a", pin(versionId, "target")));
        JsonNode before = expectGoal(created, 201);

        JsonNode after = expectGoal(update(before, tag(created), "{\"minutesPerSession\":10}"), 200);

        assertThat(after.get("minutesPerSession").asInt()).isEqualTo(10);
        assertThat(after.get("criteria")).isEqualTo(before.get("criteria"));
        assertThat(after.get("skillContext")).isEqualTo(before.get("skillContext"));
    }

    @Test
    void fr03Ac03RetiredPinStaysReadableAndCanBeKept() throws Exception {
        MockHttpServletResponse created = create("key", goalBody("a", pin(versionId, "target")));
        JsonNode goal = expectGoal(created, 201);
        UUID other = criteria.createPublishedVersion();
        criteria.retire(versionId);

        assertThat(expectGoal(read(goal), 200).at("/criteria/0/selectable").asBoolean()).isFalse();
        MockHttpServletResponse kept = update(goal, tag(created),
                "{\"criteria\":[" + pin(other, "target") + "," + pin(versionId, "exploration") + "]}");
        JsonNode updated = expectGoal(kept, 200);
        assertThat(updated.get("criteria").findValuesAsString("criterionVersionId"))
                .containsExactly(other.toString(), versionId.toString());
        assertThat(updated.at("/criteria/1/role").asString()).isEqualTo("exploration");

        MockHttpServletResponse removed = update(goal, tag(kept), "{\"criteria\":[]}");
        expectGoal(removed, 200);
        expectProblem(update(goal, tag(removed), "{\"criteria\":[" + pin(versionId, "target") + "]}"),
                409, "criterion_retired");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "{} | -",
            "{\"title\":null} | #/title",
            "{\"title\":\" \"} | #/title",
            "{\"skillContext\":\" \"} | #/skillContext",
            "{\"minutesPerSession\":0} | #/minutesPerSession",
            "{\"criteria\":null} | #/criteria",
            "{\"criteria\":[{\"role\":\"target\"}]} | #/criteria/0/criterionVersionId",
            "{\"minutesPerSession\":\"10\"} | -",
            "{\"state\":\"closed\"} | -" })
    void invalidEditIs422(String body, String pointer) throws Exception {
        MockHttpServletResponse created = create("key", goalBody("a"));
        JsonNode goal = expectGoal(created, 201);

        JsonNode problem = expectProblem(update(goal, tag(created), body), 422, "invalid_goal");

        if (pointer != null) {
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        }
        assertSameGoal(read(goal), created);
    }

    @Test
    void outdatedTagIs412AndMissingOrMalformedTagIs400() throws Exception {
        MockHttpServletResponse created = create("key", goalBody("a"));
        JsonNode goal = expectGoal(created, 201);
        String path = GOALS + "/" + goal.get("id").asString();
        expectGoal(update(goal, tag(created), "{\"title\":\"b\"}"), 200);

        expectProblem(update(goal, tag(created), "{\"title\":\"c\"}"), 412, "stale_revision");
        expectProblem(transition(goal, tag(created), "pause"), 412, "stale_revision");
        expectProblem(send(owner, patch(path), "{\"title\":\"c\"}"), 400, "invalid_request");
        expectProblem(update(goal, "g1", "{\"title\":\"c\"}"), 400, "invalid_request");
        expectProblem(send(owner, post(path + "/transitions"), "{\"event\":\"pause\"}"), 400, "invalid_request");
    }

    @Test
    void twoTabsWithOneTagSaveOneEdit() throws Exception {
        MockHttpServletResponse created = create("key", goalBody("a"));
        JsonNode goal = expectGoal(created, 201);

        List<MockHttpServletResponse> responses = Concurrently.run(2,
                () -> update(goal, tag(created), "{\"title\":\"b\"}"));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(200, 412);
        assertThat(savedRevisions(goal)).hasSize(2);
    }

    @Test
    void fr02Ac04GoalCanBePausedResumedClosedAndReopened() throws Exception {
        MockHttpServletResponse created = create("key", goalBody("a", pin(versionId, "target")));
        JsonNode goal = expectGoal(created, 201);
        String tag = tag(created);

        for (String step : List.of("pause:paused", "resume:active", "pause:paused", "close:closed",
                "reopen:active", "close:closed")) {
            String[] eventAndState = step.split(":");
            MockHttpServletResponse changed = transition(goal, tag, eventAndState[0]);
            assertThat(expectGoal(changed, 200).get("state").asString()).isEqualTo(eventAndState[1]);
            assertThat(tag(changed)).isNotEqualTo(tag);
            tag = tag(changed);
        }
        assertThat(savedRevisions(goal)).hasSize(1);
    }

    @Test
    void fr02Ac07ReopenedGoalKeepsItsCriteriaAndContext() throws Exception {
        MockHttpServletResponse created = create("key", goalBody("a", pin(versionId, "target")));
        ObjectNode before = (ObjectNode) expectGoal(created, 201);
        MockHttpServletResponse closed = transition(before, tag(created), "close");
        clock.advance(Duration.ofDays(30));

        ObjectNode after = (ObjectNode) expectGoal(transition(before, tag(closed), "reopen"), 200);

        assertThat(after.without("updatedAt")).isEqualTo(before.without("updatedAt"));
    }

    @ParameterizedTest
    @CsvSource({ "active,resume", "active,reopen", "paused,pause", "paused,reopen", "closed,close", "closed,pause",
            "closed,resume" })
    void eventOutsideTheStateTableIs409(String state, String event) throws Exception {
        JsonNode goal = expectGoal(create("key", goalBody("a")), 201);
        jdbc.sql("update goal set state = :state where id = cast(:id as uuid)")
                .param("state", state).param("id", goal.get("id").asString()).update();

        expectProblem(transition(goal, tag(read(goal)), event), 409, "invalid_transition");
    }

    @ParameterizedTest
    @ValueSource(strings = { "{}", "{\"event\":null}", "{\"event\":\"delete\"}", "{\"event\":\"PAUSE\"}",
            "{\"event\":0}", "{\"event\":\"pause\",\"reason\":\"x\"}" })
    void unknownEventIs422(String body) throws Exception {
        MockHttpServletResponse created = create("key", goalBody("a"));
        JsonNode goal = expectGoal(created, 201);

        expectProblem(send(owner, post(GOALS + "/" + goal.get("id").asString() + "/transitions")
                .header(HttpHeaders.IF_MATCH, tag(created)), body), 422, "invalid_goal");
    }

    @Test
    void databaseRejectsARevisionOfAnotherOwnersGoal() throws Exception {
        JsonNode goal = expectGoal(create("key", goalBody("a")), 201);
        UUID otherOwner = accounts.create();

        assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.sql("""
                insert into goal_revision (id, owner_id, goal_id, revision_no, title, created_at)
                values (:id, :owner, cast(:goal as uuid), 2, 'x', now())""")
                .param("id", UUID.randomUUID()).param("owner", otherOwner)
                .param("goal", goal.get("id").asString()).update());
    }

    @Test
    void sessionIsRequired() throws Exception {
        MockHttpServletResponse response = mvc.perform(get(GOALS)).andReturn().getResponse();

        expectProblem(response, 401, "authentication_required");
    }

    private String goalBody(String title, String... pins) {
        return """
                {"title":"%s","skillContext":"API","minutesPerSession":15,"criteria":[%s]}"""
                .formatted(title, String.join(",", pins));
    }

    private String pin(UUID criterionVersionId, String role) {
        return "{\"criterionVersionId\":\"%s\",\"role\":\"%s\"}".formatted(criterionVersionId, role);
    }

    private MockHttpServletResponse create(String key, String body) throws Exception {
        return send(owner, post(GOALS).header(ApiHeaders.IDEMPOTENCY_KEY, key), body);
    }

    private MockHttpServletResponse read(JsonNode goal) throws Exception {
        return send(owner, get(GOALS + "/" + goal.get("id").asString()));
    }

    private MockHttpServletResponse update(JsonNode goal, String tag, String body) throws Exception {
        return send(owner, patch(GOALS + "/" + goal.get("id").asString()).header(HttpHeaders.IF_MATCH, tag), body);
    }

    private MockHttpServletResponse transition(JsonNode goal, String tag, String event) throws Exception {
        return send(owner, post(GOALS + "/" + goal.get("id").asString() + "/transitions")
                .header(HttpHeaders.IF_MATCH, tag), "{\"event\":\"" + event + "\"}");
    }

    private MockHttpServletResponse send(UUID user, MockHttpServletRequestBuilder request, String body)
            throws Exception {
        return send(user, request.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private MockHttpServletResponse send(UUID user, MockHttpServletRequestBuilder request) throws Exception {
        MockHttpServletResponse response = mvc.perform(request.with(signedInAs(user))).andReturn().getResponse();
        response.setCharacterEncoding("UTF-8");
        return response;
    }

    private List<String> goalIds(String query) throws Exception {
        List<String> ids = new ArrayList<>();
        String cursor = null;
        do {
            MockHttpServletRequestBuilder request = get(GOALS + "?" + query);
            if (cursor != null) {
                request.param("cursor", cursor);
            }
            MockHttpServletResponse response = send(owner, request);
            assertThat(response.getStatus()).isEqualTo(200);
            ContractSchemas.assertMatches("uc01-goals", "GoalList", response.getContentAsString());
            JsonNode page = json.readTree(response.getContentAsString());
            ids.addAll(page.get("items").findValuesAsString("id"));
            cursor = page.get("nextCursor").isNull() ? null : page.get("nextCursor").asString();
        } while (cursor != null);
        return ids;
    }

    private List<String> savedRevisions(JsonNode goal) {
        return jdbc.sql("""
                select concat_ws(':', revision_no, title, coalesce(skill_context, 'null'), minutes_per_session,
                    (select count(*) from goal_criterion where goal_revision_id = goal_revision.id))
                from goal_revision where goal_id = cast(:id as uuid) order by revision_no""")
                .param("id", goal.get("id").asString()).query(String.class).list();
    }

    private String tag(MockHttpServletResponse response) {
        return response.getHeader(HttpHeaders.ETAG);
    }

    private JsonNode expectGoal(MockHttpServletResponse response, int status) throws Exception {
        String body = response.getContentAsString();
        assertThat(response.getStatus()).as(body).isEqualTo(status);
        assertThat(response.getHeaders(HttpHeaders.CACHE_CONTROL)).containsExactly("no-store");
        assertThat(tag(response)).matches(ApiHeaders.ENTITY_TAG_PATTERN);
        ContractSchemas.assertMatches("uc01-goals", "Goal", body);
        return json.readTree(body);
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        String body = response.getContentAsString();
        assertThat(response.getStatus()).as(body).isEqualTo(status);
        ContractSchemas.assertMatches("uc01-goals", "Problem", body);
        JsonNode problem = json.readTree(body);
        assertThat(problem.get("code").asString()).isEqualTo(code);
        return problem;
    }

    private String notFoundBody(MockHttpServletResponse response) throws Exception {
        ObjectNode problem = (ObjectNode) expectProblem(response, 404, "resource_not_found");
        problem.remove("correlationId");
        return problem.toString();
    }

    private void assertSameGoal(MockHttpServletResponse actual, MockHttpServletResponse expected) throws Exception {
        assertThat(actual.getContentAsString()).isEqualTo(expected.getContentAsString());
        assertThat(tag(actual)).isEqualTo(tag(expected));
    }
}
