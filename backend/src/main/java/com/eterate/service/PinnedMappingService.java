package com.eterate.service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.eterate.common.dto.PinnedMapping;
import com.eterate.common.dto.request.CreateRunRequest;
import com.eterate.common.entity.Goal;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.entity.RunMapping;

public interface PinnedMappingService {

    boolean areReadable(UUID ownerId, List<UUID> decisionIds);

    Set<RunMapping> pin(Goal goal, CreateRunRequest scope);

    List<PinnedMapping> findPinned(InferenceRun run);

    Set<UUID> findCriteriaWithChanges(InferenceRun run);
}
