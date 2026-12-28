package com.eterate.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.eterate.common.dto.CriterionMapping;
import com.eterate.common.dto.IdempotentRequest;
import com.eterate.common.dto.MappingDraft;
import com.eterate.common.dto.ProposalDraft;
import com.eterate.common.dto.ProposalPosition;
import com.eterate.common.dto.request.AssociationTarget;
import com.eterate.common.dto.request.DecideMappingRequest;
import com.eterate.common.dto.response.FieldProblem;
import com.eterate.common.dto.response.MappingDecisionResponse;
import com.eterate.common.dto.response.MappingProposalResponse;
import com.eterate.common.dto.response.MappingProposalsResponse;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.entity.Association;
import com.eterate.common.entity.CriterionCondition;
import com.eterate.common.entity.CriterionVersion;
import com.eterate.common.entity.Evidence;
import com.eterate.common.entity.EvidenceMapping;
import com.eterate.common.entity.EvidenceRevision;
import com.eterate.common.entity.GoalRevision;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.entity.MappingDecision;
import com.eterate.common.entity.MappingProposal;
import com.eterate.common.entity.RunCriterion;
import com.eterate.common.entity.RunEvidence;
import com.eterate.common.enums.Currentness;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.MappingChoice;
import com.eterate.common.enums.RunState;
import com.eterate.common.enums.TaskKind;
import com.eterate.exception.BadRequestException;
import com.eterate.exception.ConflictException;
import com.eterate.exception.InvalidAnswerException;
import com.eterate.exception.InvalidInputException;
import com.eterate.exception.NotFoundException;
import com.eterate.mapper.MappingMapper;
import com.eterate.repository.CriterionVersionRepository;
import com.eterate.repository.EvidenceMappingRepository;
import com.eterate.repository.EvidenceRepository;
import com.eterate.repository.EvidenceRevisionRepository;
import com.eterate.repository.GoalRepository;
import com.eterate.repository.GoalRevisionRepository;
import com.eterate.repository.InferenceRunRepository;
import com.eterate.repository.MappingDecisionRepository;
import com.eterate.repository.MappingProposalRepository;
import com.eterate.service.CurrentnessService;
import com.eterate.service.IdempotencyService;
import com.eterate.service.MappingService;
import com.eterate.util.CursorCodec;
import com.eterate.util.NormalizedText;
import com.eterate.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MappingServiceImpl implements MappingService {

    private final EvidenceMappingRepository mappings;
    private final MappingProposalRepository proposals;
    private final MappingDecisionRepository decisions;
    private final InferenceRunRepository runs;
    private final GoalRepository goals;
    private final GoalRevisionRepository goalRevisions;
    private final EvidenceRepository evidenceItems;
    private final EvidenceRevisionRepository evidenceRevisions;
    private final CriterionVersionRepository criterionVersions;
    private final CurrentnessService currentness;
    private final IdempotencyService idempotency;
    private final MappingMapper mapper;
    private final CursorCodec cursors;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(InferenceRun run, MappingDraft draft) {
        List<ProposalDraft> drafts = draft.criteria().stream()
                .flatMap(criterion -> criterion.proposals().stream()).toList();
        EvidenceMapping mapping = mappings.save(new EvidenceMapping(run, draft.modelOrigin(),
                drafts.isEmpty() ? joinReasons(draft) : null));
        Map<UUID, NormalizedText> texts = evidenceRevisions.findAllById(pinnedRevisionIds(run)).stream()
                .collect(Collectors.toMap(EvidenceRevision::getId, revision -> new NormalizedText(revision.getText())));
        proposals.saveAll(drafts.stream().map(proposal -> new MappingProposal(mapping,
                buildAssociation(proposal, texts), proposal.reason())).toList());
    }

    @Override
    public MappingProposalsResponse listProposals(UUID ownerId, UUID runId, String cursor, int limit) {
        ProposalPosition after = cursor == null
                ? ProposalPosition.start(runId)
                : cursors.decode(cursor, ProposalPosition.class);
        InferenceRun run = runs.findByIdAndOwnerId(runId, ownerId)
                .filter(found -> found.getTaskKind() == TaskKind.MAPPING).orElseThrow(NotFoundException::new);
        if (!after.runId().equals(runId)) {
            throw new BadRequestException();
        }
        if (run.getState() != RunState.SUCCEEDED) {
            throw new ConflictException(ErrorCode.MAPPING_NOT_READY);
        }
        EvidenceMapping mapping = mappings.findByRun(runId).orElseThrow();
        List<MappingProposal> rows = proposals.findPageAfter(mapping.getId(), after.id(), Limit.of(limit + 1));
        PageResponse<MappingProposalResponse> page = PageResponse.of(rows, limit, mapper::toProposalResponse,
                proposal -> cursors.encode(new ProposalPosition(runId, proposal.getId())));
        return new MappingProposalsResponse(runId, run.getGoalRevisionId(), run.getMethodVersion(),
                usesCurrentInputs(run) ? Currentness.CURRENT : Currentness.HISTORICAL, page.items(),
                page.nextCursor(), mapping.getNoMatchReason());
    }

    @Override
    @Transactional
    public MappingDecisionResponse decide(UUID ownerId, UUID proposalId, String idempotencyKey,
            DecideMappingRequest request) {
        requireCorrectionOnlyWhenCorrecting(request);
        MappingProposal proposal = proposals.findForUpdate(proposalId, ownerId).orElseThrow(NotFoundException::new);
        DecideMappingRequest content = new DecideMappingRequest(request.expectedDecisionId(), request.choice(),
                Texts.strip(request.reason()), request.correction());
        IdempotentRequest submission = new IdempotentRequest(ownerId, "recordMappingDecision", idempotencyKey,
                List.of(proposalId, content));
        return idempotency.execute(submission, MappingDecisionResponse.class, () -> save(proposal, content));
    }

    private String joinReasons(MappingDraft draft) {
        return draft.criteria().stream().map(CriterionMapping::noMatchReason).filter(Objects::nonNull).distinct()
                .collect(Collectors.joining("\n"));
    }

    private Association buildAssociation(ProposalDraft proposal, Map<UUID, NormalizedText> texts) {
        String excerpt = Optional.ofNullable(texts.get(proposal.evidenceRevisionId()))
                .flatMap(text -> text.excerpt(proposal.start(), proposal.end()))
                .orElseThrow(() -> new InvalidAnswerException("passage outside the run"));
        return new Association(proposal.criterionVersionId(), proposal.conditionRef(), proposal.evidenceRevisionId(),
                proposal.start(), proposal.end(), excerpt);
    }

    private void requireCorrectionOnlyWhenCorrecting(DecideMappingRequest request) {
        boolean corrects = request.choice() == MappingChoice.CORRECT;
        if (corrects != (request.correction() != null)) {
            throw new InvalidInputException(ErrorCode.INVALID_INPUT, new FieldProblem("#/correction",
                    corrects ? "is required for correct" : "is not used by " + request.choice().getValue()));
        }
    }

    private MappingDecisionResponse save(MappingProposal proposal, DecideMappingRequest content) {
        InferenceRun run = proposal.getMapping().getRun();
        if (!usesCurrentInputs(run)) {
            throw new ConflictException(ErrorCode.MAPPING_STALE);
        }
        if (!Objects.equals(proposal.getLatestDecisionId(), content.expectedDecisionId())) {
            throw new ConflictException(ErrorCode.DECISION_CHANGED);
        }
        Association association = switch (content.choice()) {
            case CONFIRM -> proposal.getOriginal();
            case CORRECT -> correct(run, content.correction());
            case REJECT -> null;
        };
        MappingDecision decision = decisions.save(new MappingDecision(proposal, content.choice(), content.reason(),
                association));
        UUID previousId = proposal.getLatestDecisionId();
        Set<UUID> criterionVersionIds = proposal.getCriterionVersionIds();
        proposal.decide(decision);
        if (proposal.differsFrom(previousId)) {
            currentness.mappingChanged(proposal, criterionVersionIds);
        }
        return mapper.toDecisionResponse(decision);
    }

    private Association correct(InferenceRun run, AssociationTarget target) {
        UUID versionId = target.criterionVersionId();
        boolean knownCondition = criterionVersionIds(run).contains(versionId)
                && conditionRefs(versionId).contains(target.conditionRef());
        if (!knownCondition) {
            throw invalidMapping("conditionRef", "must be a condition of a criterion in this run");
        }
        if (!pinnedRevisionIds(run).contains(target.evidenceRevisionId())) {
            throw invalidMapping("evidenceRevisionId", "must be evidence of this run");
        }
        EvidenceRevision revision = evidenceRevisions.findById(target.evidenceRevisionId()).orElseThrow();
        String excerpt = new NormalizedText(revision.getText()).excerpt(target.start(), target.end())
                .orElseThrow(() -> invalidMapping("end", "must close a passage with text in this revision"));
        return new Association(versionId, target.conditionRef(), revision.getId(), target.start(), target.end(),
                excerpt);
    }

    private InvalidInputException invalidMapping(String field, String detail) {
        return new InvalidInputException(ErrorCode.INVALID_MAPPING, new FieldProblem("#/correction/" + field, detail));
    }

    private Set<String> conditionRefs(UUID criterionVersionId) {
        CriterionVersion version = criterionVersions.findById(criterionVersionId).orElseThrow();
        return version.getConditions().stream().map(CriterionCondition::getRef).collect(Collectors.toSet());
    }

    private boolean usesCurrentInputs(InferenceRun run) {
        GoalRevision pinned = goalRevisions.findById(run.getGoalRevisionId()).orElseThrow();
        GoalRevision current = goals.findById(run.getGoalId()).orElseThrow().getCurrentRevision();
        Map<UUID, Evidence> items = evidenceItems.findAllById(run.getEvidence().stream()
                .map(RunEvidence::getEvidenceId).toList()).stream()
                .collect(Collectors.toMap(Evidence::getId, Function.identity()));
        return current.hasSameSkillContext(pinned)
                && current.getCriterionVersionIds().containsAll(criterionVersionIds(run))
                && run.getEvidence().stream().allMatch(pin -> items.get(pin.getEvidenceId()).getCurrentRevision()
                        .getId().equals(pin.getEvidenceRevisionId()));
    }

    private Set<UUID> criterionVersionIds(InferenceRun run) {
        return run.getCriteria().stream().map(RunCriterion::getCriterionVersionId).collect(Collectors.toSet());
    }

    private Set<UUID> pinnedRevisionIds(InferenceRun run) {
        return run.getEvidence().stream().map(RunEvidence::getEvidenceRevisionId).collect(Collectors.toSet());
    }
}
