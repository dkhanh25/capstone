package com.eterate.service;

import java.util.UUID;

import com.eterate.common.entity.GoalRevision;

public interface CurrentnessService {

    void evidenceChanged(UUID evidenceId);

    void goalChanged(GoalRevision previous, GoalRevision current);
}
