package com.eterate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.eterate.common.dto.EmailMessage;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestInbox;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class RecoveryControllerTests {

    private static final String CONTRACT = "uc00-accounts";
    private static final String NEW_PASSWORD = "mật khẩu mới đủ dài";
    private static final String INVALID_LINK = "invalid_recovery_challenge";
    private static final Pattern LINK = Pattern.compile("/reset-password#id=([0-9a-f-]{36})&token=(\\S{43})\\s");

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
    TestInbox inbox;

    @Autowired
    TransactionTemplate transactions;

    private UUID account;
    private String email;

    @BeforeEach
    void setUp() {
        clock.reset();
        account = accounts.createWithPassword();
        email = TestAccounts.emailOf(account);
    }

    @Test
    void fr01Ac01OwnerRegainsAccessWithANewPassword() throws Exception {
        expectRequested(request(email.toUpperCase()));
        expectNoContent(confirm(latestLink(1), NEW_PASSWORD));

        assertThat(signIn(NEW_PASSWORD).getStatus()).isEqualTo(200);
        expectProblem(signIn(TestAccounts.PASSWORD), 401, "invalid_credentials");
    }

    @Test
    void newPasswordEndsEverySessionOfThatAccountOnly() throws Exception {
        String phone = token(signIn(TestAccounts.PASSWORD));
        String laptop = token(signIn(TestAccounts.PASSWORD));
        String stranger = token(signIn(TestAccounts.emailOf(accounts.createWithPassword()), TestAccounts.PASSWORD));

        request(email);
        assertThat(readSession(phone).getStatus()).isEqualTo(200);
        expectNoContent(confirm(latestLink(1), NEW_PASSWORD));

        expectProblem(readSession(phone), 401, "authentication_required");
        expectProblem(readSession(laptop), 401, "authentication_required");
        assertThat(readSession(stranger).getStatus()).isEqualTo(200);
    }

    @Test
    void htmlAndPlainEmailCarryTheSameLink() throws Exception {
        request(email);
        Link link = latestLink(1);

        EmailMessage message = inbox.messagesTo(email).getFirst();

        assertThat(message.html()).contains(email,
                "/reset-password#id=" + link.id() + "&amp;token=" + link.token() + "\"", "cid:logo")
                .doesNotContain("{{");
        assertThat(message.text()).contains(email, "15 phút").doesNotContain("{{");
    }

    @Test
    void tokenIsNeverStoredInReadableForm() throws Exception {
        request(email);
        Link link = latestLink(1);

        String stored = jdbc.sql("select row_to_json(r)::text from account_recovery r where account_id = :id")
                .param("id", account).query(String.class).single();

        assertThat(stored).doesNotContain(link.token());
    }

    @Test
    void unknownEmailGetsTheSameAnswerAndLimitButNoEmail() throws Exception {
        String unknown = UUID.randomUUID() + "@example.test";

        assertThat(request(unknown).getContentAsString()).isEqualTo(request(email).getContentAsString());

        for (String address : List.of(email, unknown)) {
            for (int resend = 0; resend < 3; resend++) {
                expectRequested(request(address));
            }
            MockHttpServletResponse limited = request(address.toUpperCase());
            expectProblem(limited, 429, "rate_limited");
            assertThat(limited.getHeader(HttpHeaders.RETRY_AFTER)).isEqualTo("900");
        }
        assertThat(inbox.messagesTo(email)).hasSize(4);
        assertThat(inbox.messagesTo(unknown)).isEmpty();
    }

    @Test
    void linkWorksOnceAndNeedsTheRightIdAndToken() throws Exception {
        request(email);
        Link link = latestLink(1);

        expectProblem(confirm(new Link(link.id(), "x".repeat(43)), NEW_PASSWORD), 422, INVALID_LINK);
        expectProblem(confirm(new Link(UUID.randomUUID().toString(), link.token()), NEW_PASSWORD), 422, INVALID_LINK);
        expectProblem(confirm(new Link("rec1", link.token()), NEW_PASSWORD), 422, INVALID_LINK);
        assertThat(signIn(TestAccounts.PASSWORD).getStatus()).isEqualTo(200);

        expectNoContent(confirm(link, NEW_PASSWORD));
        expectProblem(confirm(link, "another long password"), 422, INVALID_LINK);
        assertThat(signIn(NEW_PASSWORD).getStatus()).isEqualTo(200);
    }

    @Test
    void linkExpiresExactlyAfterFifteenMinutes() throws Exception {
        request(email);
        clock.advance(Duration.ofMinutes(15));
        expectProblem(confirm(latestLink(1), NEW_PASSWORD), 422, INVALID_LINK);

        request(email);
        clock.advance(Duration.ofMinutes(15).minusMillis(1));
        expectNoContent(confirm(latestLink(2), NEW_PASSWORD));
    }

    @Test
    void anotherRequestKeepsTheEarlierLinkUntilOneIsUsed() throws Exception {
        request(email);
        Link first = latestLink(1);
        request(email);
        Link second = latestLink(2);

        expectNoContent(confirm(first, NEW_PASSWORD));
        expectProblem(confirm(second, NEW_PASSWORD), 422, INVALID_LINK);
    }

    @Test
    void simultaneousConfirmationsChangeThePasswordOnce() throws Exception {
        request(email);
        Link link = latestLink(1);

        List<MockHttpServletResponse> responses = Concurrently.run(4, () -> confirm(link, NEW_PASSWORD));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus)
                .containsExactlyInAnyOrder(204, 422, 422, 422);
    }

    @Test
    void signInWithTheOldPasswordCannotSlipPastTheReset() throws Exception {
        try (ExecutorService other = Executors.newSingleThreadExecutor()) {
            Future<MockHttpServletResponse> signIn = transactions.execute(status -> {
                jdbc.sql("update account set password_hash = 'changed' where id = :id").param("id", account).update();
                Future<MockHttpServletResponse> pending = other.submit(() -> signIn(TestAccounts.PASSWORD));
                await().atMost(Duration.ofSeconds(20)).until(() -> pending.isDone() || isWaitingForALock());
                return pending;
            });

            expectProblem(signIn.get(), 401, "invalid_credentials");
        }
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "token | \"\" | #/token",
            "token | null | #/token",
            "newPassword | \"14 characters!\" | #/newPassword",
            "newPassword | null | #/newPassword",
            "password | \"a long enough password\" | -" })
    void invalidConfirmationIs422AndKeepsTheLink(String field, String value, String pointer) throws Exception {
        request(email);
        Link link = latestLink(1);
        ObjectNode body = json.createObjectNode().put("token", link.token()).put("newPassword", NEW_PASSWORD);
        body.set(field, json.readTree(value));

        JsonNode problem = expectProblem(api.send(post("/api/v1/recoveries/" + link.id() + "/confirm"),
                body.toString()), 422, "invalid_input");

        if (pointer != null) {
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        }
        expectNoContent(confirm(link, NEW_PASSWORD));
    }

    @Test
    void invalidRequestsAreRejected() throws Exception {
        expectProblem(request("not an email"), 422, "invalid_input");
        expectProblem(api.send(post("/api/v1/recoveries"), "{"), 400, "invalid_request");
    }

    private boolean isWaitingForALock() {
        return jdbc.sql("select exists (select 1 from pg_locks where not granted)").query(Boolean.class).single();
    }

    private MockHttpServletResponse request(String address) throws Exception {
        return api.send(post("/api/v1/recoveries"), json.createObjectNode().put("email", address).toString());
    }

    private MockHttpServletResponse confirm(Link link, String password) throws Exception {
        return api.send(post("/api/v1/recoveries/" + link.id() + "/confirm"),
                json.createObjectNode().put("token", link.token()).put("newPassword", password).toString());
    }

    private MockHttpServletResponse signIn(String password) throws Exception {
        return signIn(email, password);
    }

    private MockHttpServletResponse signIn(String address, String password) throws Exception {
        return api.send(post("/api/v1/sessions"),
                json.createObjectNode().put("email", address).put("password", password).toString());
    }

    private MockHttpServletResponse readSession(String token) throws Exception {
        return api.send(get("/api/v1/sessions/current").header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    private String token(MockHttpServletResponse grant) throws Exception {
        return api.expectBody(grant, 200, CONTRACT, "AccessGrant").get("accessToken").asString();
    }

    private Link latestLink(int expectedMessages) throws Exception {
        List<EmailMessage> messages = inbox.messagesTo(email);
        assertThat(messages).hasSize(expectedMessages);
        Matcher link = LINK.matcher(messages.getLast().text());
        assertThat(link.find()).isTrue();
        return new Link(link.group(1), link.group(2));
    }

    private void expectRequested(MockHttpServletResponse response) throws Exception {
        api.expectBody(response, 202, CONTRACT, "Requested");
    }

    private void expectNoContent(MockHttpServletResponse response) throws Exception {
        assertThat(response.getStatus()).as(response.getContentAsString()).isEqualTo(204);
        assertThat(response.getContentAsString()).isEmpty();
        assertThat(response.getHeaders(HttpHeaders.CACHE_CONTROL)).containsExactly("no-store");
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, CONTRACT);
    }

    private record Link(String id, String token) {
    }
}
