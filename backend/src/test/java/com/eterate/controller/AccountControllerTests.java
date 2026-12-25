package com.eterate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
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
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class AccountControllerTests {

    private static final String CONTRACT = "uc00-accounts";
    private static final String PASSWORD = "mật khẩu đủ dài";
    private static final Pattern LINK = Pattern.compile("/verify-email#id=([0-9a-f-]{36})&token=(\\S{43})\\s");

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

    private String email;

    @BeforeEach
    void setUp() {
        clock.reset();
        email = UUID.randomUUID() + "@example.test";
    }

    @Test
    void fr01Ac01AccountIsUsableOnlyAfterTheEmailIsVerified() throws Exception {
        expectRequested(register(email, PASSWORD));
        expectProblem(signIn(email, PASSWORD), 401, "invalid_credentials");

        Link link = latestLink(1);
        expectNoContent(confirm(link, PASSWORD));

        JsonNode grant = api.expectBody(signIn(email, PASSWORD), 200, CONTRACT, "AccessGrant");
        assertThat(grant.at("/session/displayName").asString()).isEqualTo("Lan");
        assertThat(grant.at("/session/roles").toString()).isEqualTo("[\"learner\"]");
        assertThat(grant.at("/session/accountId").asString()).isNotEqualTo(link.id());
    }

    @Test
    void htmlAndPlainEmailCarryTheSameLink() throws Exception {
        register(email, PASSWORD);
        Link link = latestLink(1);

        EmailMessage message = inbox.messagesTo(email).getFirst();

        assertThat(message.html()).contains(email, "/verify-email#id=" + link.id() + "&amp;token=" + link.token() + "\"",
                "cid:logo").doesNotContain("{{");
        assertThat(message.text()).contains(email, "15 phút").doesNotContain("{{");
    }

    @Test
    void passwordAndTokenAreNeverStoredInReadableForm() throws Exception {
        register(email, PASSWORD);
        Link link = latestLink(1);

        String stored = jdbc.sql("select row_to_json(r)::text from account_registration r where email = :email")
                .param("email", email).query(String.class).single();

        assertThat(stored).doesNotContain(PASSWORD, link.token()).contains("{pbkdf2-sha256-600k}");
    }

    @Test
    void emailIgnoresLetterCase() throws Exception {
        register(email.toUpperCase(), PASSWORD);
        expectNoContent(confirm(latestLink(1), PASSWORD));

        assertThat(signIn(email.toUpperCase(), PASSWORD).getStatus()).isEqualTo(200);
        assertThat(signIn(email, PASSWORD).getStatus()).isEqualTo(200);
    }

    @Test
    void passwordTypedWithCombiningMarksIsTheSamePassword() throws Exception {
        register(email, "e\u0301 e\u0301 e\u0301 e\u0301 e\u0301 e\u0301");

        expectNoContent(confirm(latestLink(1), "é é é é é é"));
    }

    @Test
    void duplicateRegistrationLooksTheSameAndChangesNothing() throws Exception {
        UUID existing = accounts.createWithPassword();
        String existingEmail = TestAccounts.emailOf(existing);

        MockHttpServletResponse duplicate = register(existingEmail, PASSWORD);

        assertThat(duplicate.getContentAsString()).isEqualTo(register(email, PASSWORD).getContentAsString());
        assertThat(inbox.messagesTo(existingEmail)).isEmpty();
        assertThat(signIn(existingEmail, TestAccounts.PASSWORD).getStatus()).isEqualTo(200);
        expectProblem(signIn(existingEmail, PASSWORD), 401, "invalid_credentials");
    }

    @Test
    void someoneElsesPendingRegistrationCannotBlockOrTakeOverAnEmail() throws Exception {
        register(email, "attacker password");
        Link attackerLink = latestLink(1);
        register(email, PASSWORD);
        Link ownerLink = latestLink(2);

        expectProblem(confirm(attackerLink, PASSWORD), 422, "invalid_verification_challenge");
        expectNoContent(confirm(ownerLink, PASSWORD));
        expectProblem(confirm(attackerLink, "attacker password"), 422, "invalid_verification_challenge");
        assertThat(signIn(email, PASSWORD).getStatus()).isEqualTo(200);
    }

    @Test
    void linkWorksOnceAndNeedsTheRightTokenAndPassword() throws Exception {
        register(email, PASSWORD);
        Link link = latestLink(1);

        expectProblem(confirm(link, "wrong password here"), 422, "invalid_verification_challenge");
        expectProblem(confirm(new Link(link.id(), "x".repeat(43)), PASSWORD), 422, "invalid_verification_challenge");
        expectProblem(confirm(new Link(UUID.randomUUID().toString(), link.token()), PASSWORD), 422,
                "invalid_verification_challenge");
        expectProblem(confirm(new Link("ev1", link.token()), PASSWORD), 422, "invalid_verification_challenge");
        expectNoContent(confirm(link, PASSWORD));
        expectProblem(confirm(link, PASSWORD), 422, "invalid_verification_challenge");
    }

    @Test
    void linkExpiresExactlyAfterFifteenMinutes() throws Exception {
        register(email, PASSWORD);
        clock.advance(Duration.ofMinutes(15));

        expectProblem(confirm(latestLink(1), PASSWORD), 422, "invalid_verification_challenge");

        expectRequested(resend(email));
        clock.advance(Duration.ofMinutes(15).minusMillis(1));
        expectNoContent(confirm(latestLink(2), PASSWORD));
    }

    @Test
    void resentLinkReplacesThePreviousOne() throws Exception {
        register(email, PASSWORD);
        Link first = latestLink(1);
        expectRequested(resend(email));
        Link second = latestLink(2);

        expectProblem(confirm(first, PASSWORD), 422, "invalid_verification_challenge");
        expectNoContent(confirm(second, PASSWORD));
    }

    @Test
    void simultaneousConfirmationsActivateOnce() throws Exception {
        register(email, PASSWORD);
        Link link = latestLink(1);

        List<MockHttpServletResponse> responses = Concurrently.run(4, () -> confirm(link, PASSWORD));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(204, 422, 422, 422);
    }

    @Test
    void resendsAreLimitedTheSameWayWithOrWithoutAnAccount() throws Exception {
        String unknown = UUID.randomUUID() + "@example.test";
        register(email, PASSWORD);

        for (String address : List.of(email, unknown)) {
            for (int i = 0; i < 3; i++) {
                expectRequested(resend(address));
            }
            MockHttpServletResponse limited = resend(address.toUpperCase());
            expectProblem(limited, 429, "rate_limited");
            assertThat(limited.getHeader(HttpHeaders.RETRY_AFTER)).isEqualTo("900");
        }
        assertThat(inbox.messagesTo(email)).hasSize(4);
        assertThat(inbox.messagesTo(unknown)).isEmpty();
    }

    @Test
    void limitWindowSlides() throws Exception {
        for (int i = 0; i < 3; i++) {
            expectRequested(resend(email));
            clock.advance(Duration.ofMinutes(4));
        }
        MockHttpServletResponse limited = resend(email);
        expectProblem(limited, 429, "rate_limited");
        assertThat(limited.getHeader(HttpHeaders.RETRY_AFTER)).isEqualTo("180");

        clock.advance(Duration.ofMinutes(3));
        expectRequested(resend(email));
        expectProblem(resend(email), 429, "rate_limited");
    }

    @Test
    void simultaneousResendsCannotPassTheLimit() throws Exception {
        List<MockHttpServletResponse> responses = Concurrently.run(6, () -> resend(email));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus)
                .containsExactlyInAnyOrder(202, 202, 202, 429, 429, 429);
    }

    @Test
    void repeatedRegistrationsOfOneEmailAreLimited() throws Exception {
        for (int i = 0; i < 3; i++) {
            expectRequested(register(email, PASSWORD));
        }

        expectProblem(register(email, PASSWORD), 429, "rate_limited");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "displayName | \" \" | #/displayName",
            "displayName | null | #/displayName",
            "email | \"\" | #/email",
            "email | null | #/email",
            "email | \"not an email\" | #/email",
            "email | \"a@b.test\\nBcc: c@d.test\" | #/email",
            "password | \"14 characters!\" | #/password",
            "password | null | #/password",
            "operator | true | -" })
    void invalidRegistrationIs422(String field, String value, String pointer) throws Exception {
        ObjectNode body = json.createObjectNode().put("displayName", "Lan").put("email", email)
                .put("password", PASSWORD);
        body.set(field, json.readTree(value));

        JsonNode problem = expectProblem(api.send(post("/api/v1/accounts"), body.toString()), 422, "invalid_input");

        if (pointer != null) {
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        }
    }

    @Test
    void brokenJsonIs400() throws Exception {
        expectProblem(api.send(post("/api/v1/accounts"), "{"), 400, "invalid_request");
    }

    private MockHttpServletResponse register(String address, String password) throws Exception {
        return api.send(post("/api/v1/accounts"), json.createObjectNode().put("displayName", " Lan ")
                .put("email", address).put("password", password).toString());
    }

    private MockHttpServletResponse resend(String address) throws Exception {
        return api.send(post("/api/v1/email-verifications"),
                json.createObjectNode().put("email", address).toString());
    }

    private MockHttpServletResponse confirm(Link link, String password) throws Exception {
        return api.send(post("/api/v1/email-verifications/" + link.id() + "/confirm"),
                json.createObjectNode().put("token", link.token()).put("password", password).toString());
    }

    private MockHttpServletResponse signIn(String address, String password) throws Exception {
        return api.send(post("/api/v1/sessions"),
                json.createObjectNode().put("email", address).put("password", password).toString());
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
