package com.eterate.integration;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import com.eterate.common.dto.CitationDraft;
import com.eterate.exception.InvalidAssessmentException;
import com.eterate.job.AnswerChecker;
import com.eterate.support.TestTasks;
import com.sun.net.httpserver.HttpServer;
import jakarta.validation.Validation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GeminiHttpExchangeTests {

    private final CountDownLatch arrived = new CountDownLatch(1);
    private final CountDownLatch release = new CountDownLatch(1);
    private HttpServer server;
    private GeminiHttpExchange transport;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.start();
        transport = new GeminiHttpExchange("test-only",
                URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/v1beta/models/"));
    }

    @AfterEach
    void stop() {
        release.countDown();
        server.stop(0);
    }

    @ParameterizedTest
    @ValueSource(strings = {"S2", "S1", "invented"})
    void checksProviderCitationsAgainstTheSubmittedEvidence(String ref) {
        var task = TestTasks.task();
        var model = new GeminiAssessmentModel("gemini-test", "Use the evidence", "medium", transport);
        var json = JsonMapper.builder().build();
        String answer = """
                {"conditions":[
                {"ref":"R1","segmentRefs":["%s"],"check":"Input","finding":"supported","reason":"Sent zero."},
                {"ref":"R2","segmentRefs":[],"check":"Bug","finding":"missing","reason":"No defect described."},
                {"ref":"R3","segmentRefs":[],"check":"Limit","finding":"missing","reason":"No limits described."}],
                "explanation":"One example.","limitation":"Only one case.","unresolvedQuestion":null}""".formatted(ref);
        var content = Map.of("parts", List.of(Map.of("text", answer)));
        var candidate = Map.of("finishReason", "STOP", "content", content);
        byte[] reply = json.writeValueAsBytes(Map.of("candidates", List.of(candidate)));
        server.createContext("/", request -> {
            try (request) {
                request.getRequestBody().readAllBytes();
                request.sendResponseHeaders(200, reply.length);
                request.getResponseBody().write(reply);
            }
        });

        var result = model.assess(task.prompt(), Duration.ofSeconds(5));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var checker = new AnswerChecker(factory.getValidator());
            if ("S2".equals(ref)) {
                var source = task.segments().get(ref);
                var condition = checker.toDraft(task, result).conditions().getFirst();
                assertThat(condition.citations()).containsExactly(
                        new CitationDraft(source.evidenceRevisionId(), source.start(), source.end()));
            }
            else {
                assertThatThrownBy(() -> checker.toDraft(task, result))
                        .isInstanceOf(InvalidAssessmentException.class);
            }
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {200, 307, 429, 503})
    void sendsOneRequestAndDiscardsErrorBodies(int status) throws Exception {
        AtomicInteger calls = new AtomicInteger();
        server.createContext("/", request -> {
            try (request) {
                calls.incrementAndGet();
                String body = new String(request.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                if (!request.getRequestMethod().equals("POST")
                        || !request.getRequestURI().toString().equals("/v1beta/models/gemini-test:generateContent")
                        || !"test-only".equals(request.getRequestHeaders().getFirst("x-goog-api-key"))
                        || !"application/json".equals(request.getRequestHeaders().getFirst("Content-Type"))
                        || !body.equals("{\"input\":\"đánh giá\"}")) {
                    request.sendResponseHeaders(400, -1);
                    return;
                }
                byte[] bytes = "nội dung".getBytes(StandardCharsets.UTF_8);
                request.getResponseHeaders().add("Location", "/redirect");
                request.sendResponseHeaders(status, bytes.length);
                request.getResponseBody().write(bytes);
            }
        });
        var reply = transport.generate("gemini-test", "{\"input\":\"đánh giá\"}", Duration.ofSeconds(3));
        assertThat(calls.get()).isOne();
        assertThat(reply.status()).isEqualTo(status);
        assertThat(reply.body()).isEqualTo(status == 200 ? "nội dung" : "");
        assertThat(reply.toString()).doesNotContain("nội dung", "test-only");
    }

    @Test
    void rejectsModelPathsBeforeSending() {
        assertThatThrownBy(() -> transport.generate("//other.test/path", "{}", Duration.ofSeconds(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void usesTheWorkerDeadline() {
        stall();
        assertThatThrownBy(() -> transport.generate("example", "{}", Duration.ofMillis(200)))
                .isInstanceOf(HttpTimeoutException.class);
    }

    @Test
    void interruptsAnInFlightRequest() throws Exception {
        stall();
        var call = new FutureTask<>(() -> {
            try {
                transport.generate("example", "{}", Duration.ofSeconds(15));
                return false;
            }
            catch (InterruptedException ex) {
                return true;
            }
        });
        Thread caller = Thread.startVirtualThread(call);
        assertThat(arrived.await(5, TimeUnit.SECONDS)).isTrue();
        caller.interrupt();
        assertThat(call.get(3, TimeUnit.SECONDS)).isTrue();
    }

    private void stall() {
        server.createContext("/", request -> {
            try (request) {
                arrived.countDown();
                release.await(5, TimeUnit.SECONDS);
            }
            catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        });
    }
}
