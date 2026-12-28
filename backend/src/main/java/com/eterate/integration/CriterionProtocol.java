package com.eterate.integration;

import java.util.List;

import com.eterate.common.dto.ConditionBrief;
import com.eterate.common.dto.CriterionPrompt;
import com.eterate.common.dto.EvidenceBrief;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

public abstract class CriterionProtocol<A> extends ModelProtocol<CriterionPrompt, A> {

    private static final String EXCLUSIONS = """
             The learner removed the links in exclusions. Do not cite a listed segment for that condition, and judge \
            the condition from the other segments. A removed link does not say whether the condition is met.""";

    protected CriterionProtocol(String instructionPath, String task, String schema) {
        super(instructionPath, task, schema);
    }

    @Override
    public String message(CriterionPrompt prompt) {
        ArrayNode evidence = json.createArrayNode();
        for (EvidenceBrief item : prompt.evidence()) {
            ObjectNode numbered = evidence.addObject().put("item", evidence.size());
            numbered.setAll((ObjectNode) json.valueToTree(item));
        }
        boolean excludes = !prompt.exclusions().isEmpty();
        return data("criterion", prompt.criterion()) + data("goal", prompt.goal()) + data("evidence", evidence)
                + (excludes ? data("exclusions", prompt.exclusions()) : "") + task(excludes ? EXCLUSIONS : "");
    }

    @Override
    public ObjectNode answerSchema(CriterionPrompt prompt) {
        List<ConditionBrief> conditions = prompt.criterion().conditions();
        ObjectNode answer = schema();
        ObjectNode list = (ObjectNode) answer.at("/properties/conditions");
        list.put("minItems", conditions.size()).put("maxItems", conditions.size());
        ArrayNode refs = ((ObjectNode) list.at("/items/properties/ref")).putArray("enum");
        conditions.forEach(condition -> refs.add(condition.ref()));
        return answer;
    }

    @Override
    protected A toAnswer(JsonNode answer) {
        require(answer.path("conditions").isArray());
        return readConditions(answer);
    }

    protected abstract A readConditions(JsonNode answer);
}
