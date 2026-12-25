package com.eterate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.support.ApiClient;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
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
class SessionControllerTests {

    private static final String CONTRACT = "uc00-accounts";
    private static final String CURRENT = "/api/v1/sessions/current";
    private static final String CHALLENGE = "Bearer realm=\"eterate\"";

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

    private UUID account;

    @BeforeEach
    void setUp() {
        clock.reset();
        account = accounts.createWithPassword();
    }

    @Test
    void fr01Ac01SignInReturnsATokenThatOpensTheSession() throws Exception {
        JsonNode grant = signedIn();

        assertThat(grant.get("tokenType").asString()).isEqualTo("Bearer");
        assertThat(grant.get("session")).isEqualTo(json.readTree("""
                {"accountId":"%s","displayName":"Test","roles":["learner"],
                "idleExpiresAt":"2026-12-20T10:30:00Z","absoluteExpiresAt":"2026-12-21T10:00:00Z"}"""
                .formatted(account)));
        assertThat(expectSession(read(token(grant)))).isEqualTo(grant.get("session"));
    }

    @Test
    void tokenIsStoredOnlyAsAHash() throws Exception {
        String token = token(signedIn());

        assertThat(jdbc.sql("select row_to_json(s)::text from access_session s where account_id = :id")
                .param("id", account).query(String.class).single()).doesNotContain(token);
    }

    @Test
    void failedSignInsAllLookTheSame() throws Exception {
        List<String> bodies = new ArrayList<>();

        for (MockHttpServletResponse response : List.of(
                signIn(TestAccounts.emailOf(account), "wrong password here"),
                signIn(UUID.randomUUID() + "@example.test", TestAccounts.PASSWORD))) {
            ObjectNode problem = (ObjectNode) expectProblem(response, 401, "invalid_credentials");
            assertThat(response.getHeader(HttpHeaders.WWW_AUTHENTICATE)).isEqualTo(CHALLENGE);
            bodies.add(problem.without("correlationId").toString());
        }

        assertThat(bodies.getFirst()).isEqualTo(bodies.getLast());
    }

    @Test
    void signInAttemptsAreLimitedPerEmailAndAddress() throws Exception {
        String email = TestAccounts.emailOf(account);
        for (int i = 0; i < 10; i++) {
            expectProblem(signIn(email, "wrong password here"), 401, "invalid_credentials");
        }

        MockHttpServletResponse limited = signIn(email, TestAccounts.PASSWORD);
        expectProblem(limited, 429, "rate_limited");
        assertThat(limited.getHeader(HttpHeaders.RETRY_AFTER)).isEqualTo("900");
        assertThat(signInFrom("203.0.113.7", email, TestAccounts.PASSWORD).getStatus()).isEqualTo(200);

        clock.advance(Duration.ofMinutes(15));
        assertThat(signIn(email, TestAccounts.PASSWORD).getStatus()).isEqualTo(200);
    }

    @Test
    void successfulSignInResetsTheAttempts() throws Exception {
        String email = TestAccounts.emailOf(account);
        for (int round = 0; round < 2; round++) {
            for (int i = 0; i < 6; i++) {
                expectProblem(signIn(email, "wrong password here"), 401, "invalid_credentials");
            }
            assertThat(signIn(email, TestAccounts.PASSWORD).getStatus()).isEqualTo(200);
        }
    }

    @Test
    void sessionEndsAfterThirtyIdleMinutes() throws Exception {
        String token = token(signedIn());
        clock.advance(Duration.ofMinutes(30).minusMillis(1));
        assertThat(expectSession(read(token)).get("idleExpiresAt").asString()).isEqualTo("2026-12-20T10:59:59.999Z");

        clock.advance(Duration.ofMinutes(30));
        expectSignedOut(read(token));
    }

    @Test
    void everyValidRequestExtendsTheSessionButNeverPastOneDay() throws Exception {
        String token = token(signedIn());
        for (int i = 0; i < 49; i++) {
            clock.advance(Duration.ofMinutes(29));
            assertThat(authorized(get("/api/v1/goals"), token).getStatus()).isEqualTo(200);
        }

        JsonNode session = expectSession(read(token));
        assertThat(session.get("idleExpiresAt")).isEqualTo(session.get("absoluteExpiresAt"));
        assertThat(session.get("absoluteExpiresAt").asString()).isEqualTo("2026-12-21T10:00:00Z");

        clock.advance(Duration.ofMinutes(19));
        expectSignedOut(read(token));
    }

    @Test
    void fr01Ac01SignOutEndsOnlyThisDevice() throws Exception {
        String phone = token(signedIn());
        String laptop = token(signedIn());

        MockHttpServletResponse signedOut = authorized(delete(CURRENT), phone);

        assertThat(signedOut.getStatus()).isEqualTo(204);
        expectSignedOut(read(phone));
        expectSignedOut(authorized(delete(CURRENT), phone));
        expectSession(read(laptop));
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "Bearer", "Bearer x", "Basic %s", "%s", "Bearer %s extra", "Bearer  %s" })
    void otherAuthorizationHeadersAreRejected(String header) throws Exception {
        String token = token(signedIn());

        expectSignedOut(api.send(get(CURRENT).header(HttpHeaders.AUTHORIZATION, header.formatted(token))));
    }

    @Test
    void tokenIsNotAcceptedFromCookieOrQuery() throws Exception {
        String token = token(signedIn());

        expectSignedOut(api.send(get(CURRENT + "?access_token=" + token)));
        expectSignedOut(api.send(get(CURRENT).cookie(new Cookie("access_token", token))));
        expectSignedOut(api.send(get(CURRENT)));
    }

    @Test
    void oldTokenDoesNotBlockSigningInAgain() throws Exception {
        String token = token(signedIn());
        clock.advance(Duration.ofHours(1));

        assertThat(api.send(post("/api/v1/sessions").header(HttpHeaders.AUTHORIZATION, "Bearer " + token),
                credentials(TestAccounts.emailOf(account), TestAccounts.PASSWORD)).getStatus()).isEqualTo(200);
        assertThat(jdbc.sql("select count(*) from access_session where account_id = :id").param("id", account)
                .query(Integer.class).single()).isEqualTo(1);
    }

    @Test
    void fr01Ac02OperatorRoleOpensNoPrivateData() throws Exception {
        String owner = token(signedIn());
        String goal = api.expectBody(authorizedCreateGoal(owner), 201, "uc01-goals", "Goal").get("id").asString();
        account = accounts.createWithPassword();
        jdbc.sql("update account set operator = true where id = :id").param("id", account).update();
        JsonNode operator = signedIn();

        assertThat(operator.at("/session/roles").toString()).isEqualTo("[\"learner\",\"operator\"]");
        assertThat(authorized(get("/probe/operator"), token(operator)).getStatus()).isEqualTo(200);
        assertThat(authorized(get("/probe/operator"), owner).getStatus()).isEqualTo(403);
        assertThat(authorized(get("/api/v1/goals/" + goal), token(operator)).getStatus()).isEqualTo(404);
        assertThat(authorized(get("/api/v1/goals/" + goal), owner).getStatus()).isEqualTo(200);
    }

    @Test
    void displayNameCanBeChanged() throws Exception {
        JsonNode grant = signedIn();
        clock.advance(Duration.ofMinutes(5));

        JsonNode renamed = expectSession(rename(token(grant), "{\"displayName\":\" Minh Anh \"}"));

        assertThat(renamed.get("displayName").asString()).isEqualTo("Minh Anh");
        assertThat(renamed.get("idleExpiresAt").asString()).isEqualTo("2026-12-20T10:35:00Z");
        assertThat(expectSession(read(token(grant)))).isEqualTo(renamed);
    }

    @ParameterizedTest
    @ValueSource(strings = { "{\"displayName\":\" \"}", "{\"displayName\":null}", "{}",
            "{\"displayName\":\"a\",\"email\":\"b@c.test\"}" })
    void invalidRenameIs422AndKeepsTheName(String body) throws Exception {
        String token = token(signedIn());

        expectProblem(rename(token, body), 422, "invalid_input");

        assertThat(expectSession(read(token)).get("displayName").asString()).isEqualTo("Test");
    }

    @Test
    void invalidCredentialsShapeIs422() throws Exception {
        expectProblem(signIn("not an email", "x"), 422, "invalid_input");
        expectProblem(signIn("a@b.test", ""), 422, "invalid_input");
    }

    private JsonNode signedIn() throws Exception {
        return api.expectBody(signIn(TestAccounts.emailOf(account), TestAccounts.PASSWORD), 200, CONTRACT,
                "AccessGrant");
    }

    private String token(JsonNode grant) {
        return grant.get("accessToken").asString();
    }

    private String credentials(String email, String password) {
        return json.createObjectNode().put("email", email).put("password", password).toString();
    }

    private MockHttpServletResponse signIn(String email, String password) throws Exception {
        return api.send(post("/api/v1/sessions"), credentials(email, password));
    }

    private MockHttpServletResponse signInFrom(String address, String email, String password) throws Exception {
        return api.send(post("/api/v1/sessions").with(request -> {
            request.setRemoteAddr(address);
            return request;
        }), credentials(email, password));
    }

    private MockHttpServletResponse read(String token) throws Exception {
        return authorized(get(CURRENT), token);
    }

    private MockHttpServletResponse rename(String token, String body) throws Exception {
        return api.send(patch("/api/v1/accounts/current").header(HttpHeaders.AUTHORIZATION, "Bearer " + token), body);
    }

    private MockHttpServletResponse authorizedCreateGoal(String token) throws Exception {
        return api.send(post("/api/v1/goals").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header(ApiHeaders.IDEMPOTENCY_KEY, "key"),
                "{\"title\":\"a\",\"skillContext\":null,\"minutesPerSession\":null,\"criteria\":[]}");
    }

    private MockHttpServletResponse authorized(MockHttpServletRequestBuilder request, String token) throws Exception {
        return api.send(request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    private JsonNode expectSession(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 200, CONTRACT, "Session");
    }

    private void expectSignedOut(MockHttpServletResponse response) throws Exception {
        expectProblem(response, 401, "authentication_required");
        assertThat(response.getHeader(HttpHeaders.WWW_AUTHENTICATE)).isEqualTo(CHALLENGE);
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, CONTRACT);
    }
}
