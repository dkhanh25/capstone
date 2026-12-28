package com.eterate.service.impl;

import java.util.Set;
import java.util.UUID;

import com.eterate.common.entity.GoalRevision;
import com.eterate.common.entity.MappingProposal;
import com.eterate.repository.CriterionResultRepository;
import com.eterate.service.CurrentnessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class CurrentnessServiceImpl implements CurrentnessService {

    private final CriterionResultRepository results;

    @Override
    public void evidenceChanged(UUID evidenceId) {
        results.markStaleByEvidence(evidenceId);
    }

    @Override
    public void mappingChanged(MappingProposal proposal, Set<UUID> criterionVersionIds) {
        results.markStaleByMapping(proposal.getId(), criterionVersionIds);
    }

    @Override
    public void goalChanged(GoalRevision previous, GoalRevision current) {
        if (current.hasSameSkillContext(previous)) {
            results.markStaleOutside(current.getGoalId(), current.getTargetVersionIds());
        }
        else {
            results.markStaleByGoal(current.getGoalId());
        }
    }
}
