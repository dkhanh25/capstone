package com.eterate.exception;

import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.support.ContractSchemas;
import com.eterate.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static com.eterate.support.TestUsers.signedInAs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@IntegrationTest
class ErrorHandlingTests {

    private static final String VALID = """
            {"title":"a","expectedId":null,"items":[]}""";

    @Autowired
    MockMvc mvc;

    @Test
    void nullIsAcceptedAndKeptForARequiredNullableField() throws Exception {
        send(post("/probe/body"), VALID).andExpect(status().isOk())
                .andExpect(content().json(VALID, JsonCompareMode.STRICT));
    }

    @Test
    void missingSessionIs401() throws Exception {
        ResultActions result = mvc.perform(get("/probe/items/" + UUID.randomUUID()));
        expectProblem(result, 401, "authentication_required")
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer realm=\"eterate\""));
    }

    @Test
    void missingRoleIs403() throws Exception {
        expectProblem(send(get("/probe/operator")), 403, "forbidden");
    }

    @ParameterizedTest
    @ValueSource(strings = { "/probe/items/not-a-uuid", "/probe/nothing-here" })
    void unparsableIdAndUnknownRouteAre404(String path) throws Exception {
        expectProblem(send(get(path)), 404, "resource_not_found");
    }

    @Test
    void badQueryParameterIs400() throws Exception {
        expectProblem(send(get("/probe/items/" + UUID.randomUUID() + "?limit=x")), 400, "invalid_request");
    }

    @Test
    void brokenJsonIs400() throws Exception {
        expectProblem(send(post("/probe/body"), "{\"title\":"), 400, "invalid_request");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"title\":\"a\",\"items\":[]}",
            "{\"title\":\"a\",\"expectedId\":null,\"items\":[],\"extra\":1}",
            "{\"title\":\"a\",\"expectedId\":null,\"items\":{}}" })
    void missingUnknownOrWronglyTypedFieldIs422(String body) throws Exception {
        expectProblem(send(post("/probe/body"), body), 422, "invalid_input");
    }

    @Test
    void numberOutOfRangeIs422() throws Exception {
        expectProblem(send(post("/probe/amount"), "{\"amount\":99999999999}"), 422, "invalid_input");
    }

    @Test
    void wellFormedButUnknownIdInTheBodyIs404() throws Exception {
        expectProblem(send(post("/probe/reference"), "{\"id\":\"gap-r3-a1\"}"), 404, "resource_not_found");
    }

    @ParameterizedTest
    @ValueSource(strings = { "{\"id\":\"a b\"}", "{\"id\":\"\"}", "{\"id\":7}", "{\"id\":null}" })
    void malformedIdInTheBodyIs422(String body) throws Exception {
        expectProblem(send(post("/probe/reference"), body), 422, "invalid_input");
    }

    @Test
    void invalidFieldsAreNamedByPointer() throws Exception {
        String body = """
                {"title":"a","expectedId":null,"items":[{"name":" "}]}""";
        expectProblem(send(post("/probe/body"), body), 422, "invalid_input")
                .andExpect(jsonPath("$.errors[0].pointer").value("#/items/0/name"));
    }

    @Test
    void missingOrMalformedHeaderIs400EvenWithAnInvalidBody() throws Exception {
        expectProblem(send(post("/probe/header-and-body"), VALID), 400, "invalid_request");
        expectProblem(send(post("/probe/header-and-body").header(ApiHeaders.IDEMPOTENCY_KEY, "bad key"), "{\"title\":\" \",\"expectedId\":null}"),
                400, "invalid_request");
    }

    @Test
    void invalidBodyUsesTheCodeOfTheOperation() throws Exception {
        MockHttpServletRequestBuilder request = post("/probe/header-and-body").header(ApiHeaders.IDEMPOTENCY_KEY, "key-1");
        expectProblem(send(request, "{\"title\":\" \",\"expectedId\":null}"), 404, "resource_not_found");
    }

    @Test
    void unsupportedMediaTypeIs415() throws Exception {
        MockHttpServletRequestBuilder request = post("/probe/body").contentType(MediaType.TEXT_PLAIN).content("x");
        expectProblem(send(request), 415, "unsupported_media_type");
    }

    @Test
    void wrongMethodIs405() throws Exception {
        assertProblem(send(delete("/probe/body")), 405, "method_not_allowed");
    }

    @Test
    void storageFailureIs503AndUnexpectedFailureIs500WithoutDetails() throws Exception {
        expectProblem(send(get("/probe/unavailable")), 503, "service_unavailable");
        expectProblem(send(get("/probe/unexpected")), 500, "internal_error");
    }

    @Test
    void clientCorrelationIdIsIgnored() throws Exception {
        String id = send(get("/probe/unexpected").header(ApiHeaders.CORRELATION_ID, "mine"))
                .andReturn().getResponse().getHeader(ApiHeaders.CORRELATION_ID);
        assertThat(UUID.fromString(id)).isNotNull();
    }

    private ResultActions send(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.with(signedInAs(UUID.randomUUID())));
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return send(request.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions expectProblem(ResultActions result, int status, String code) throws Exception {
        assertProblem(result, status, code);
        String body = result.andReturn().getResponse().getContentAsString();
        String contract = switch (code) {
            case "forbidden" -> "uc07-catalog";
            case "invalid_input" -> "uc02-evidence";
            default -> "uc01-goals";
        };
        ContractSchemas.assertMatches(contract, "Problem", body);
        return result;
    }

    private ResultActions assertProblem(ResultActions result, int status, String code) throws Exception {
        result.andExpect(status().is(status))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(header().stringValues(HttpHeaders.CACHE_CONTROL, "no-store"))
                .andExpect(jsonPath("$.type").value("/problems/" + code.replace('_', '-')))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.code").value(code));
        MockHttpServletResponse response = result.andReturn().getResponse();
        assertThat(response.getContentAsString()).contains(response.getHeader(ApiHeaders.CORRELATION_ID))
                .doesNotContain("private detail");
        return result;
    }
}
