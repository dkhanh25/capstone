package com.eterate.common.entity;

import java.time.Instant;
import java.util.List;

import com.eterate.common.dto.CriterionExample;
import com.eterate.common.dto.SupportAnchors;
import com.eterate.common.enums.CriterionStatus;
import com.eterate.common.enums.TaskDepth;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Entity
@Table(name = "criterion_version")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CriterionVersion extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "criterion_id", nullable = false, updatable = false)
    private Criterion criterion;

    @Column(nullable = false, updatable = false)
    private int versionNo;

    @Column(nullable = false, updatable = false)
    private String versionLabel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CriterionStatus status;

    @Column(nullable = false)
    private String title;

    private String domain;

    @Enumerated(EnumType.STRING)
    private TaskDepth taskDepth;

    private String goalContext;

    @ElementCollection
    @OrderColumn(name = "position")
    @CollectionTable(name = "criterion_condition", joinColumns = @JoinColumn(name = "criterion_version_id"))
    private List<CriterionCondition> conditions;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private List<String> optionalEnrichments;

    private String acceptedEvidence;

    private String inferenceLimits;

    @JdbcTypeCode(SqlTypes.JSON)
    private SupportAnchors supportAnchors;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private List<CriterionExample> examples;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private List<String> prerequisites;

    @ElementCollection
    @OrderColumn(name = "position")
    @CollectionTable(name = "criterion_source", joinColumns = @JoinColumn(name = "criterion_version_id"))
    private List<CriterionSource> sources;

    private String adaptationRationale;

    private Instant publishedAt;

    public boolean isSelectable() {
        return status == CriterionStatus.PUBLISHED;
    }
}
