package com.eterate.common.entity;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.eterate.common.enums.CriterionRole;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

@Getter
@Entity
@Immutable
@Table(name = "goal_revision")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GoalRevision extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID goalId;

    @Column(nullable = false, updatable = false)
    private int revisionNo;

    @Column(nullable = false, updatable = false)
    private String title;

    @Column(updatable = false)
    private String skillContext;

    @Column(updatable = false)
    private Integer minutesPerSession;

    @ElementCollection
    @OrderColumn(name = "position")
    @CollectionTable(name = "goal_criterion", joinColumns = @JoinColumn(name = "goal_revision_id"))
    private List<GoalCriterion> criteria;

    public GoalRevision(Goal goal, int revisionNo, String title, String skillContext, Integer minutesPerSession,
            List<GoalCriterion> criteria) {
        this.ownerId = goal.getOwnerId();
        this.goalId = goal.getId();
        this.revisionNo = revisionNo;
        this.title = title;
        this.skillContext = skillContext;
        this.minutesPerSession = minutesPerSession;
        this.criteria = criteria;
    }

    public boolean hasSameSkillContext(GoalRevision other) {
        return Objects.equals(skillContext, other.getSkillContext());
    }

    public Set<UUID> getCriterionVersionIds() {
        return criteria.stream().map(GoalCriterion::getCriterionVersionId).collect(Collectors.toSet());
    }

    public Set<UUID> getTargetVersionIds() {
        return criteria.stream().filter(pin -> pin.getRole() == CriterionRole.TARGET)
                .map(GoalCriterion::getCriterionVersionId).collect(Collectors.toSet());
    }
}
