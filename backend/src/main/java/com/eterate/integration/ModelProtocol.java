package com.eterate.integration;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.eterate.common.dto.ConditionBrief;
import com.eterate.common.dto.CriterionPrompt;
import com.eterate.common.dto.EvidenceBrief;
import com.eterate.common.enums.TaskKind;
import com.eterate.exception.InvalidAnswerException;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

public abstract class ModelProtocol<A> {

    private static final String EXCLUSIONS = """
             The learner removed the links in exclusions. Do not cite a listed segment for that condition, and judge \
            the condition from the other segments. A removed link does not say whether the condition is met.""";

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

    protected abstract A toAnswer(JsonNode answer);

    public String instruction() {
        return instruction;
    }

    public String message(CriterionPrompt prompt) {
        ArrayNode evidence = json.createArrayNode();
        for (EvidenceBrief item : prompt.evidence()) {
            ObjectNode numbered = evidence.addObject().put("item", evidence.size());
            numbered.setAll((ObjectNode) json.valueToTree(item));
        }
        boolean excludes = !prompt.exclusions().isEmpty();
        return data("criterion", prompt.criterion()) + data("goal", prompt.goal()) + data("evidence", evidence)
                + (excludes ? data("exclusions", prompt.exclusions()) : "")
                + "<task>\n" + task + (excludes ? EXCLUSIONS : "") + "\n</task>";
    }

    public ObjectNode answerSchema(CriterionPrompt prompt) {
        List<ConditionBrief> conditions = prompt.criterion().conditions();
        ObjectNode answer = (ObjectNode) json.readTree(schema);
        ObjectNode list = (ObjectNode) answer.at("/properties/conditions");
        list.put("minItems", conditions.size()).put("maxItems", conditions.size());
        ArrayNode refs = ((ObjectNode) list.at("/items/properties/ref")).putArray("enum");
        conditions.forEach(condition -> refs.add(condition.ref()));
        return answer;
    }

    public A read(String text) {
        try {
            JsonNode answer = json.readTree(text.substring(text.indexOf('{'), text.lastIndexOf('}') + 1));
            require(answer.path("conditions").isArray());
            return toAnswer(answer);
        }
        catch (JacksonException | IndexOutOfBoundsException ex) {
            throw invalid();
        }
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

    private String data(String tag, Object value) {
        String text = json.writeValueAsString(value).replace("</", "<\\/");
        return "<" + tag + ">\n" + text + "\n</" + tag + ">\n\n";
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
