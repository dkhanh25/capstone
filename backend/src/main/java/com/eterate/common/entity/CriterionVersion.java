package com.eterate.common.entity;

import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;

import com.eterate.common.dto.CriterionContent;
import com.eterate.common.dto.CriterionExample;
import com.eterate.common.dto.PersonalContent;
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

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private List<String> declaredSources;

    private Instant publishedAt;

    private Instant retiredAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "valid_review_id")
    private CriterionReview validReview;

    public CriterionVersion(Criterion criterion, int versionNo, String versionLabel, CriterionContent content) {
        this.criterion = criterion;
        this.versionNo = versionNo;
        this.versionLabel = versionLabel;
        this.status = CriterionStatus.DRAFT;
        this.declaredSources = List.of();
        replaceContent(content);
    }

    public CriterionVersion(Criterion criterion, int versionNo, PersonalContent content) {
        this.criterion = criterion;
        this.versionNo = versionNo;
        this.versionLabel = String.valueOf(versionNo);
        this.status = CriterionStatus.PERSONAL;
        this.title = content.title();
        this.conditions = IntStream.range(0, content.conditions().size())
                .mapToObj(i -> new CriterionCondition("R" + (i + 1), content.conditions().get(i))).toList();
        this.optionalEnrichments = List.of();
        this.examples = List.of();
        this.prerequisites = List.of();
        this.sources = List.of();
        this.declaredSources = content.sources();
    }

    public void replaceContent(CriterionContent content) {
        this.title = content.title();
        this.domain = content.domain();
        this.taskDepth = content.taskDepth();
        this.goalContext = content.goalContext();
        this.conditions = content.conditions().stream().map(CriterionCondition::new).toList();
        this.optionalEnrichments = content.optionalEnrichments();
        this.acceptedEvidence = content.acceptedEvidence();
        this.inferenceLimits = content.inferenceLimits();
        this.supportAnchors = content.supportAnchors();
        this.examples = content.examples();
        this.prerequisites = content.prerequisites();
        this.sources = content.sources().stream().map(CriterionSource::new).toList();
        this.adaptationRationale = content.adaptationRationale();
        this.validReview = null;
    }

    public void acceptReview(CriterionReview review) {
        this.validReview = review;
    }

    public boolean isApprovedBy(String reviewId) {
        return validReview != null && validReview.approves() && validReview.getId().toString().equals(reviewId);
    }

    public void publish(Instant now) {
        this.status = CriterionStatus.PUBLISHED;
        this.publishedAt = now;
    }

    public void retire(Instant now) {
        this.status = CriterionStatus.RETIRED;
        this.retiredAt = now;
    }

    public boolean isSelectable() {
        return status == CriterionStatus.PUBLISHED
                || status == CriterionStatus.PERSONAL && criterion.getArchivedAt() == null;
    }
}
