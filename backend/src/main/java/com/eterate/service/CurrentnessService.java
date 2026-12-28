package com.eterate.service;

import java.util.Set;
import java.util.UUID;

import com.eterate.common.entity.GoalRevision;
import com.eterate.common.entity.MappingProposal;

public interface CurrentnessService {

    void evidenceChanged(UUID evidenceId);

    void mappingChanged(MappingProposal proposal, Set<UUID> criterionVersionIds);

    void goalChanged(GoalRevision previous, GoalRevision current);
}
