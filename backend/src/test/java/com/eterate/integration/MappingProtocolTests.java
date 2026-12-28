package com.eterate.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.eterate.common.dto.MappingAnswer;
import com.eterate.common.enums.PassageLink;
import com.eterate.exception.InvalidAnswerException;
import com.eterate.support.TestPrompts;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

class MappingProtocolTests {

    private static final String ANSWER = """
            {"conditions":[{"ref":"R1","passages":[{"first":"S1","last":"S1","check":"private","link":"direct",
            "reason":"Nêu ca thử."}]}],"noMatchReason":null}""";

    private final MappingProtocol protocol = new MappingProtocol();

    @Test
    void sendsTheInstructionThatWasTried() throws IOException {
        assertThat(protocol.instruction().lines())
                .containsExactlyElementsOf(Files.readAllLines(Path.of("../evaluation/mapping/instruction.txt")));
        assertThat(protocol.message(TestPrompts.oneCondition())).contains("<\\/evidence>", "noMatchReason")
                .doesNotContain("exclusions");
    }

    @Test
    void schemaAsksForTheCheckBeforeTheLink() {
        JsonNode conditions = protocol.answerSchema(TestPrompts.oneCondition()).at("/properties/conditions");

        assertThat(conditions.at("/items/properties/passages/items/properties").propertyNames())
                .containsExactly("first", "last", "check", "link", "reason");
        assertThat(conditions.at("/items/properties/ref/enum").toString()).isEqualTo("[\"R1\"]");
        assertThat(conditions.get("minItems").asInt()).isOne();
    }

    @Test
    void readsPassagesAndDropsThePrivateCheck() {
        MappingAnswer answer = protocol.read("```json\n" + ANSWER + "\n```");

        assertThat(answer.conditions().getFirst().passages()).singleElement()
                .satisfies(passage -> assertThat(passage.link()).isEqualTo(PassageLink.DIRECT));
        assertThat(answer.toString()).doesNotContain("private");
    }

    @Test
    void answerInTheWrongShapeIsInvalid() {
        for (String text : List.of("", "{}", ANSWER.replace("direct", "maybe"), ANSWER.replace("\"S1\"", "1"),
                ANSWER.replace(",\"noMatchReason\":null", ""), ANSWER.replace("\"check\":\"private\",", ""))) {
            assertThatExceptionOfType(InvalidAnswerException.class).as(text)
                    .isThrownBy(() -> protocol.read(text));
        }
    }
}
