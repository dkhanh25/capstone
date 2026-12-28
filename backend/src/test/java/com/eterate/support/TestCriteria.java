package com.eterate.support;

import java.util.Locale;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TestCriteria {

    public static final String CONTENT = ContractFixtures.read("uc07-catalog")
            .at("/setup/publishedVersion/content").toString();

    private final JdbcClient jdbc;

    TestCriteria(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public static String newCode() {
        return "T-" + UUID.randomUUID().toString().substring(0, 23).toUpperCase(Locale.ROOT);
    }

    @Transactional
    public UUID createCriterion(String code) {
        UUID id = UUID.randomUUID();
        jdbc.sql("insert into criterion (id, code, created_at) values (:id, :code, now())")
                .param("id", id).param("code", code).update();
        return id;
    }

    public UUID createPublishedVersion() {
        return createVersion(createCriterion(newCode()), 1, "published");
    }

    public void retire(UUID versionId) {
        jdbc.sql("update criterion_version set status = 'retired', retired_at = now() where id = :id")
                .param("id", versionId).update();
    }

    @Transactional
    public UUID createVersion(UUID criterionId, int versionNo, String status) {
        UUID id = UUID.randomUUID();
        jdbc.sql("""
                insert into criterion_version (id, criterion_id, version_no, version_label, status, title, domain,
                    task_depth, goal_context, optional_enrichments, accepted_evidence, inference_limits,
                    support_anchors, examples, prerequisites, adaptation_rationale, published_at, retired_at,
                    created_at, updated_at, version)
                select :id, :criterionId, :versionNo, '0.' || :versionNo, :status, content ->> 'title',
                    content ->> 'domain', content ->> 'taskDepth', content ->> 'goalContext',
                    content -> 'optionalEnrichments', content ->> 'acceptedEvidence', content ->> 'inferenceLimits',
                    content -> 'supportAnchors', content -> 'examples', content -> 'prerequisites',
                    content ->> 'adaptationRationale', '2026-12-20T09:00:00Z',
                    case when :status = 'retired' then now() end, now(), now(), 0
                from cast(:content as jsonb) content""")
                .param("id", id).param("criterionId", criterionId).param("versionNo", versionNo)
                .param("status", status).param("content", CONTENT).update();
        jdbc.sql("""
                insert into criterion_condition (criterion_version_id, position, ref, title, text)
                select :id, position - 1, item ->> 'ref', item ->> 'title', item ->> 'text'
                from jsonb_array_elements(cast(:content as jsonb) -> 'conditions')
                    with ordinality as conditions (item, position)""")
                .param("id", id).param("content", CONTENT).update();
        jdbc.sql("""
                insert into criterion_source (criterion_version_id, position, title, url, version, accessed_on,
                    locator, claim, reuse_status)
                select :id, position - 1, item ->> 'title', item ->> 'url', item ->> 'version',
                    cast(item ->> 'accessedOn' as date), item ->> 'locator', item ->> 'claim', item ->> 'reuseStatus'
                from jsonb_array_elements(cast(:content as jsonb) -> 'sources')
                    with ordinality as sources (item, position)""")
                .param("id", id).param("content", CONTENT).update();
        return id;
    }
}
