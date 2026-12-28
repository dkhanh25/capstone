package com.eterate.integration;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import com.eterate.common.dto.ModelPrompt;
import com.eterate.common.enums.TaskKind;
import com.eterate.exception.InvalidAnswerException;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

public abstract class ModelProtocol<P extends ModelPrompt, A> {

    protected final JsonMapper json = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .build();
    private final String instruction;
    private final String task;
    private final String schema;

    protected ModelProtocol(String instructionPath, String task, String schema) {
        this.instruction = readInstruction(instructionPath);
        this.task = task;
        this.schema = schema;
    }

    public abstract TaskKind taskKind();

    public abstract String message(P prompt);

    public abstract ObjectNode answerSchema(P prompt);

    protected abstract A toAnswer(JsonNode answer);

    public String instruction() {
        return instruction;
    }

    public A read(String text) {
        try {
            return toAnswer(json.readTree(text.substring(text.indexOf('{'), text.lastIndexOf('}') + 1)));
        }
        catch (JacksonException | IndexOutOfBoundsException ex) {
            throw invalid();
        }
    }

    protected ObjectNode schema() {
        return (ObjectNode) json.readTree(schema);
    }

    protected String data(String tag, Object value) {
        String text = json.writeValueAsString(value).replace("</", "<\\/");
        return "<" + tag + ">\n" + text + "\n</" + tag + ">\n\n";
    }

    protected String task(String addition) {
        return "<task>\n" + task + addition + "\n</task>";
    }

    protected void requireText(JsonNode node, String... fields) {
        for (String field : fields) {
            require(node.path(field).isString());
        }
    }

    protected void requireTextOrNull(JsonNode node, String field) {
        require(node.path(field).isString() || node.path(field).isNull());
    }

    protected void require(boolean valid) {
        if (!valid) {
            throw invalid();
        }
    }

    private InvalidAnswerException invalid() {
        return new InvalidAnswerException("Invalid model response");
    }

    private static String readInstruction(String path) {
        try {
            return new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8);
        }
        catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
