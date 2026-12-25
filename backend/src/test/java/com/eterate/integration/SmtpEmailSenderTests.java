package com.eterate.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.eterate.common.dto.EmailMessage;
import com.eterate.config.EmailProperties;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Testcontainers
class SmtpEmailSenderTests {

    @Container
    static final GenericContainer<?> MAILPIT = new GenericContainer<>("axllent/mailpit:v1.35")
            .withExposedPorts(1025, 8025);

    @Test
    void vietnameseTextArrivesUnchanged() throws Exception {
        EmailMessage message = new EmailMessage("lan@example.test", "Xác minh email", "Chào bạn,\nMở link: https://x.test/#a=b",
                "<p>Chào bạn</p><img src=\"cid:logo\">");

        sender(MAILPIT.getMappedPort(1025)).send(message);

        JsonNode received = read("/api/v1/message/latest");
        assertThat(received.at("/From/Address").asString()).isEqualTo("no-reply@eterate.test");
        assertThat(received.at("/To/0/Address").asString()).isEqualTo(message.to());
        assertThat(received.get("Subject").asString()).isEqualTo(message.subject());
        assertThat(received.get("Text").asString().replace("\r\n", "\n").strip()).isEqualTo(message.text());
        assertThat(received.get("HTML").asString()).contains("<p>Chào bạn</p>");
        assertThat(received.at("/Inline/0/ContentID").asString()).isEqualTo("logo");
        assertThat(received.at("/Inline/0/ContentType").asString()).isEqualTo("image/png");
    }

    @Test
    void unreachableServerIsAMailException() {
        assertThatExceptionOfType(MailException.class)
                .isThrownBy(() -> sender(1).send(new EmailMessage("lan@example.test", "a", "b", "c")));
    }

    @Test
    void messageNeverPrintsItsRecipientOrText() {
        assertThat(new EmailMessage("lan@example.test", "Xác minh", "secret-link", "secret-link"))
                .hasToString("EmailMessage[subject=Xác minh]");
    }

    private EmailSender sender(int port) {
        JavaMailSenderImpl mail = new JavaMailSenderImpl();
        mail.setHost(MAILPIT.getHost());
        mail.setPort(port);
        return new SmtpEmailSender(mail, new EmailProperties("no-reply@eterate.test"));
    }

    private JsonNode read(String path) throws Exception {
        URI uri = URI.create("http://" + MAILPIT.getHost() + ":" + MAILPIT.getMappedPort(8025) + path);
        try (HttpClient http = HttpClient.newHttpClient()) {
            return new JsonMapper().readTree(http.send(HttpRequest.newBuilder(uri).build(),
                    HttpResponse.BodyHandlers.ofString()).body());
        }
    }
}
