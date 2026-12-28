package com.eterate.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import com.eterate.common.dto.PlanStepRow;
import com.eterate.common.entity.PlanRevision;
import com.eterate.common.enums.ActionState;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PlanRevisionRepository extends JpaRepository<PlanRevision, UUID> {

    String SELECT_STEP = """
            select new com.eterate.common.dto.PlanStepRow(action.id, action.version, revision.id,
                revision.revisionNo, index(entry), action.state,
                case when action.state <> PAUSED then action.stateReason end,
                revision.task, revision.expectedOutput, revision.completionCondition, revision.estimatedMinutes,
                source, result, action.updatedAt)
            from PlanRevision plan join plan.actions entry
                join Action action on action.id = entry.actionId
                join ActionRevision revision on revision.id = entry.actionRevisionId
                left join action.sourcePriority source
                left join action.latestResult result
            """;

    @Query(SELECT_STEP + "where plan.id = :planRevisionId and action.id = :actionId")
    PlanStepRow findStep(UUID planRevisionId, UUID actionId);

    @Query(SELECT_STEP + """
            where plan.id = :planRevisionId and plan.ownerId = :ownerId and action.state in :states
              and index(entry) > :position
            order by index(entry)""")
    List<PlanStepRow> findStepsAfter(UUID ownerId, UUID planRevisionId, Collection<ActionState> states, int position,
            Limit limit);
}
