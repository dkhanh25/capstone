package com.eterate.common.entity;

import java.util.List;
import java.util.UUID;

import com.eterate.common.dto.SuggestedStep;
import com.eterate.common.enums.SuggestionKind;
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

@Getter
@Entity
@Table(name = "suggestion_version")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SuggestionVersion extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "suggestion_id", updatable = false)
    private Suggestion suggestion;

    @Column(nullable = false, updatable = false)
    private UUID runId;

    @Column(nullable = false, updatable = false)
    private int versionNo;

    @Column(updatable = false)
    private UUID baseRevisionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private SuggestionKind kind;

    @Column(nullable = false, updatable = false)
    private String task;

    @Column(nullable = false, updatable = false)
    private String expectedOutput;

    @Column(nullable = false, updatable = false)
    private String completionCondition;

    @Column(nullable = false, updatable = false)
    private int estimatedMinutes;

    @Column(nullable = false, updatable = false)
    private String reason;

    @Column(nullable = false, updatable = false)
    private String modelOrigin;

    @ElementCollection
    @OrderColumn(name = "position")
    @CollectionTable(name = "suggestion_source", joinColumns = @JoinColumn(name = "suggestion_version_id"))
    private List<SuggestionSource> sources;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "latest_feedback_id")
    private SuggestionFeedback latestFeedback;

    public SuggestionVersion(Suggestion suggestion, RunFocus focus, SuggestedStep step,
            List<SuggestionSource> sources, String modelOrigin) {
        this.ownerId = suggestion.getOwnerId();
        this.suggestion = suggestion;
        this.runId = focus.getRunId();
        this.versionNo = suggestion.getLatestVersion() == null ? 1
                : suggestion.getLatestVersion().getVersionNo() + 1;
        this.baseRevisionId = focus.getActionRevision() == null ? null : focus.getActionRevision().getId();
        this.kind = step.kind();
        this.task = step.task();
        this.expectedOutput = step.expectedOutput();
        this.completionCondition = step.completionCondition();
        this.estimatedMinutes = step.estimatedMinutes();
        this.reason = step.reason();
        this.sources = sources;
        this.modelOrigin = modelOrigin;
    }

    public UUID getLatestFeedbackId() {
        return latestFeedback == null ? null : latestFeedback.getId();
    }

    public void rate(SuggestionFeedback feedback) {
        this.latestFeedback = feedback;
    }
}
