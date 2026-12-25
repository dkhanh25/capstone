package com.eterate.controller;

import static com.eterate.support.TestUsers.signedInAs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import javax.sql.DataSource;

import com.eterate.support.ContractSchemas;
import com.eterate.support.IntegrationTest;
import com.eterate.support.TestCriteria;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
class CatalogControllerTests {

    private static final String PATH = "/api/v1/catalog/criteria";

    @Autowired
    MockMvc mvc;

    @Autowired
    TestCriteria criteria;

    @Autowired
    JsonMapper json;

    @Autowired
    DataSource dataSource;

    private final String code = "T-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);

    @Test
    void fr03Ac01PublishedCriterionShowsItsFullContent() throws Exception {
        UUID criterionId = criteria.createCriterion(code);
        UUID versionId = criteria.createVersion(criterionId, 1, "published");

        JsonNode item = listAll(100, code).getFirst();

        assertThat(item.get("criterionId").asString()).isEqualTo(criterionId.toString());
        assertThat(item.get("criterionVersionId").asString()).isEqualTo(versionId.toString());
        assertThat(item.get("versionLabel").asString()).isEqualTo("0.1");
        assertThat(item.get("publishedAt").asString()).isEqualTo("2026-12-20T09:00:00Z");
        assertThat(item.get("content")).isEqualTo(json.readTree(TestCriteria.CONTENT));
    }

    @Test
    void draftAndRetiredVersionsAreLeftOut() throws Exception {
        UUID criterionId = criteria.createCriterion(code);
        criteria.createVersion(criterionId, 1, "retired");
        UUID published = criteria.createVersion(criterionId, 2, "published");
        criteria.createVersion(criterionId, 3, "draft");

        assertThat(versionIds(listAll(100, code))).containsExactly(published.toString());
    }

    @Test
    void pagesFollowCodeThenNewestVersion() throws Exception {
        UUID second = criteria.createCriterion(code + "-B");
        UUID first = criteria.createCriterion(code + "-A");
        String b1 = criteria.createVersion(second, 1, "published").toString();
        String a1 = criteria.createVersion(first, 1, "published").toString();
        String a2 = criteria.createVersion(first, 2, "published").toString();

        assertThat(versionIds(listAll(1, code))).containsExactly(a2, a1, b1);
        assertThat(versionIds(listAll(2, code))).containsExactly(a2, a1, b1);
    }

    @Test
    void fr03Ac02DevelopmentSeedMatchesTheContractAndCanRunAgain() throws Exception {
        ResourceDatabasePopulator seed = new ResourceDatabasePopulator(false, false, "UTF-8",
                new ClassPathResource("db/dev/R__seed_swe_tst_02.sql"));
        seed.execute(dataSource);
        seed.execute(dataSource);

        List<JsonNode> items = listAll(100, "SWE-TST-02");

        assertThat(items).hasSize(1);
        JsonNode content = items.getFirst().get("content");
        assertThat(content.get("taskDepth").asString()).isEqualTo("D2");
        assertThat(content.get("adaptationRationale").asString()).contains("D2", "chưa được rà soát");
        assertThat(content.at("/conditions").findValuesAsString("ref")).containsExactly("R1", "R2", "R3");
    }

    @ParameterizedTest
    @ValueSource(strings = { "limit=0", "limit=101", "limit=x", "cursor=", "cursor=not-a-cursor" })
    void invalidPagingIs400(String query) throws Exception {
        String body = send(get(PATH + "?" + query)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("invalid_request"))
                .andReturn().getResponse().getContentAsString();

        ContractSchemas.assertMatches("uc07-catalog", "Problem", body);
    }

    @Test
    void sessionIsRequired() throws Exception {
        mvc.perform(get(PATH)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("authentication_required"));
    }

    private List<JsonNode> listAll(int limit, String codePrefix) throws Exception {
        List<JsonNode> matches = new ArrayList<>();
        String cursor = null;
        do {
            JsonNode page = readPage(limit, cursor);
            assertThat(page.get("items").size()).isLessThanOrEqualTo(limit);
            for (JsonNode item : page.get("items")) {
                if (item.get("code").asString().startsWith(codePrefix)) {
                    matches.add(item);
                }
            }
            cursor = page.get("nextCursor").isNull() ? null : page.get("nextCursor").asString();
        } while (cursor != null);
        return matches;
    }

    private JsonNode readPage(int limit, String cursor) throws Exception {
        MockHttpServletRequestBuilder request = get(PATH).param("limit", String.valueOf(limit));
        if (cursor != null) {
            request.param("cursor", cursor);
        }
        String body = send(request).andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-store"))
                .andReturn().getResponse().getContentAsString();
        ContractSchemas.assertMatches("uc07-catalog", "PublishedCriterionList", body);
        return json.readTree(body);
    }

    private ResultActions send(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.with(signedInAs(UUID.randomUUID())));
    }

    private List<String> versionIds(List<JsonNode> items) {
        return items.stream().map(item -> item.get("criterionVersionId").asString()).toList();
    }
}
