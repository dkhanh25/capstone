package com.eterate.common.entity;

import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.Currentness;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "assessment")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Assessment extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID goalId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "run_id", updatable = false)
    private InferenceRun run;

    @Column(nullable = false, updatable = false)
    private String modelOrigin;

    @OrderBy("position")
    @OneToMany(mappedBy = "assessment", cascade = CascadeType.PERSIST)
    private List<CriterionResult> criteria;

    public Assessment(InferenceRun run, String modelOrigin, List<CriterionResult> criteria) {
        this.ownerId = run.getOwnerId();
        this.goalId = run.getGoalId();
        this.run = run;
        this.modelOrigin = modelOrigin;
        this.criteria = criteria;
        for (int i = 0; i < criteria.size(); i++) {
            criteria.get(i).attachTo(this, i);
        }
    }

    public Currentness getCurrentness() {
        boolean allCurrent = criteria.stream().allMatch(result -> result.getCurrentness() == Currentness.CURRENT);
        return allCurrent ? Currentness.CURRENT : Currentness.HISTORICAL;
    }
}
