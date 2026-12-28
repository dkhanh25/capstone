package com.eterate.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ModelTransportTests {

    private final ModelTransport transport = new ModelTransport();
    private final CountDownLatch release = new CountDownLatch(1);
    private HttpServer server;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/echo", exchange -> answer(exchange, 503,
                exchange.getRequestHeaders().getFirst("Authorization")
                        + new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)));
        server.createContext("/stalled", exchange -> {
            exchange.sendResponseHeaders(200, 0);
            exchange.getResponseBody().write('x');
            exchange.getResponseBody().flush();
            awaitRelease();
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void stopServer() {
        release.countDown();
        server.stop(0);
    }

    @Test
    void sendsTheKeyInAHeaderAndReturnsTheStatus() throws Exception {
        ModelReply reply = to("/echo").send("nội dung", Duration.ofSeconds(5));

        assertThat(reply.status()).isEqualTo(503);
        assertThat(reply.body()).isEqualTo("Bearer secretnội dung");
        assertThat(reply.toString()).doesNotContain("nội dung");
    }

    @Test
    void answerThatStartsButNeverEndsStillTimesOut() {
        assertThatThrownBy(() -> to("/stalled").send("x", Duration.ofMillis(300)))
                .isInstanceOf(HttpTimeoutException.class);
    }

    private ModelExchange to(String path) {
        return transport.to(URI.create("http://127.0.0.1:" + server.getAddress().getPort() + path), "Authorization",
                "Bearer secret");
    }

    private void answer(HttpExchange exchange, int status, String text) throws IOException {
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }

    private void awaitRelease() {
        try {
            release.await(5, TimeUnit.SECONDS);
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
