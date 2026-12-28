package com.eterate.service.impl;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.eterate.common.dto.PinnedMapping;
import com.eterate.common.dto.request.ReviewRunRequest;
import com.eterate.common.dto.response.FieldProblem;
import com.eterate.common.entity.Association;
import com.eterate.common.entity.Goal;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.entity.MappingDecision;
import com.eterate.common.entity.MappingProposal;
import com.eterate.common.entity.RunMapping;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.MappingChoice;
import com.eterate.exception.InvalidInputException;
import com.eterate.repository.MappingDecisionRepository;
import com.eterate.repository.MappingProposalRepository;
import com.eterate.service.PinnedMappingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PinnedMappingServiceImpl implements PinnedMappingService {

    private final MappingProposalRepository proposals;
    private final MappingDecisionRepository decisions;

    @Override
    public boolean areReadable(UUID ownerId, List<UUID> decisionIds) {
        return decisions.countByOwnerIdAndIdIn(ownerId, decisionIds) == decisionIds.size();
    }

    @Override
    public Set<RunMapping> pin(Goal goal, ReviewRunRequest scope) {
        if (!scope.mappingDecisionIds().present()) {
            return Set.of();
        }
        List<UUID> chosenIds = scope.mappingDecisionIds().value();
        List<MappingProposal> chosen = proposals.findByLatestDecisions(goal.getId(), chosenIds);
        if (chosen.size() != chosenIds.size() || !chosen.stream().allMatch(proposal -> isInScope(proposal, scope))) {
            throw new InvalidInputException(ErrorCode.INVALID_SCOPE, new FieldProblem("#/mappingDecisionIds",
                    "must be the latest decisions about the selected evidence and criteria"));
        }
        Stream<MappingProposal> implied = proposals.findUnreviewedOrRejected(goal.getId(),
                scope.evidenceRevisionIds(), scope.criterionVersionIds()).stream();
        return Stream.concat(chosen.stream(), implied).map(RunMapping::new).collect(Collectors.toSet());
    }

    @Override
    public List<PinnedMapping> findPinned(InferenceRun run) {
        Map<UUID, MappingProposal> found = proposalsOf(proposals.findAllById(proposalIds(run)));
        Map<UUID, MappingDecision> decided = decisions.findAllById(run.getMappings().stream()
                .map(RunMapping::getDecisionId).filter(Objects::nonNull).toList()).stream()
                .collect(Collectors.toMap(MappingDecision::getId, Function.identity()));
        return run.getMappings().stream()
                .map(pin -> toPinned(found.get(pin.getProposalId()), decided.get(pin.getDecisionId()))).toList();
    }

    @Override
    @Transactional
    public Set<UUID> findCriteriaWithChanges(InferenceRun run) {
        Map<UUID, MappingProposal> latest = proposalsOf(proposals.lockForShare(proposalIds(run)));
        Map<UUID, UUID> pinnedDecisions = new HashMap<>();
        run.getMappings().forEach(pin -> pinnedDecisions.put(pin.getProposalId(), pin.getDecisionId()));
        return latest.values().stream()
                .filter(proposal -> proposal.differsFrom(pinnedDecisions.get(proposal.getId())))
                .flatMap(proposal -> proposal.getCriterionVersionIds().stream()).collect(Collectors.toSet());
    }

    private PinnedMapping toPinned(MappingProposal proposal, MappingDecision decision) {
        if (decision == null) {
            return new PinnedMapping(null, false, proposal.getOriginal());
        }
        boolean rejected = decision.getChoice() == MappingChoice.REJECT;
        return new PinnedMapping(decision.getId(), rejected,
                rejected ? proposal.getOriginal() : decision.getAssociation());
    }

    private boolean isInScope(MappingProposal proposal, ReviewRunRequest scope) {
        MappingDecision decision = proposal.getLatestDecision();
        Association association = decision.getChoice() == MappingChoice.REJECT
                ? proposal.getOriginal()
                : decision.getAssociation();
        return scope.criterionVersionIds().contains(association.getCriterionVersionId())
                && scope.evidenceRevisionIds().contains(association.getEvidenceRevisionId());
    }

    private List<UUID> proposalIds(InferenceRun run) {
        return run.getMappings().stream().map(RunMapping::getProposalId).toList();
    }

    private Map<UUID, MappingProposal> proposalsOf(Collection<MappingProposal> found) {
        return found.stream().collect(Collectors.toMap(MappingProposal::getId, Function.identity()));
    }
}
