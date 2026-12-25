package com.eterate.support;

import static com.eterate.support.TestUsers.signedInAs;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@Component
public class ApiClient {

    private final MockMvc mvc;
    private final JsonMapper json;

    ApiClient(MockMvc mvc, JsonMapper json) {
        this.mvc = mvc;
        this.json = json;
    }

    public MockHttpServletResponse send(UUID user, MockHttpServletRequestBuilder request, String body)
            throws Exception {
        return send(user, request.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    public MockHttpServletResponse send(UUID user, MockHttpServletRequestBuilder request) throws Exception {
        return send(request.with(signedInAs(user)));
    }

    public MockHttpServletResponse send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return send(request.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    public MockHttpServletResponse send(MockHttpServletRequestBuilder request) throws Exception {
        MockHttpServletResponse response = mvc.perform(request).andReturn().getResponse();
        response.setCharacterEncoding("UTF-8");
        return response;
    }

    public List<JsonNode> listAll(UUID user, String path, String contract, String schema) throws Exception {
        List<JsonNode> items = new ArrayList<>();
        String cursor = null;
        do {
            MockHttpServletRequestBuilder request = MockMvcRequestBuilders.get(path);
            if (cursor != null) {
                request.param("cursor", cursor);
            }
            JsonNode page = expectBody(send(user, request), 200, contract, schema);
            page.get("items").forEach(items::add);
            cursor = page.get("nextCursor").isNull() ? null : page.get("nextCursor").asString();
        } while (cursor != null);
        return items;
    }

    public JsonNode expectBody(MockHttpServletResponse response, int status, String contract, String schema)
            throws Exception {
        String body = response.getContentAsString();
        assertThat(response.getStatus()).as(body).isEqualTo(status);
        assertThat(response.getHeaders(HttpHeaders.CACHE_CONTROL)).containsExactly("no-store");
        ContractSchemas.assertMatches(contract, schema, body);
        return json.readTree(body);
    }

    public JsonNode expectProblem(MockHttpServletResponse response, int status, String code, String contract)
            throws Exception {
        JsonNode problem = expectBody(response, status, contract, "Problem");
        assertThat(problem.get("code").asString()).isEqualTo(code);
        return problem;
    }

    public String notFoundBody(MockHttpServletResponse response, String contract) throws Exception {
        ObjectNode problem = (ObjectNode) expectProblem(response, 404, "resource_not_found", contract);
        problem.remove("correlationId");
        return problem.toString();
    }
}
