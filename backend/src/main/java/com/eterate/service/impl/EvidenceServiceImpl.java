package com.eterate.service.impl;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.eterate.common.dto.Change;
import com.eterate.common.dto.EvidenceRow;
import com.eterate.common.dto.IdempotentRequest;
import com.eterate.common.dto.RevisionPosition;
import com.eterate.common.dto.UpdatedAtPosition;
import com.eterate.common.dto.request.CreateEvidenceRequest;
import com.eterate.common.dto.request.UpdateEvidenceRequest;
import com.eterate.common.dto.response.EvidenceResponse;
import com.eterate.common.dto.response.EvidenceRevisionListResponse;
import com.eterate.common.dto.response.EvidenceRevisionResponse;
import com.eterate.common.dto.response.EvidenceSummaryResponse;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.entity.Evidence;
import com.eterate.common.entity.EvidenceRevision;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.SourceKind;
import com.eterate.exception.InvalidInputException;
import com.eterate.exception.NotFoundException;
import com.eterate.mapper.EvidenceMapper;
import com.eterate.repository.EvidenceRepository;
import com.eterate.repository.EvidenceRevisionRepository;
import com.eterate.repository.GoalRepository;
import com.eterate.service.CurrentnessService;
import com.eterate.service.EvidenceService;
import com.eterate.service.IdempotencyService;
import com.eterate.util.CursorCodec;
import com.eterate.util.EntityTag;
import com.eterate.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EvidenceServiceImpl implements EvidenceService {

    private final EvidenceRepository evidenceItems;
    private final EvidenceRevisionRepository revisions;
    private final GoalRepository goals;
    private final CurrentnessService currentness;
    private final IdempotencyService idempotency;
    private final EvidenceMapper mapper;
    private final CursorCodec cursors;

    @Override
    public PageResponse<EvidenceSummaryResponse> list(UUID ownerId, UUID goalId, SourceKind sourceKind, Boolean inUse,
            String cursor, int limit) {
        UpdatedAtPosition after = cursor == null
                ? UpdatedAtPosition.START
                : cursors.decode(cursor, UpdatedAtPosition.class);
        requireGoal(ownerId, goalId);
        Set<SourceKind> sourceKinds = sourceKind == null ? EnumSet.allOf(SourceKind.class) : EnumSet.of(sourceKind);
        List<EvidenceRow> rows = evidenceItems.findPageAfter(ownerId, goalId, sourceKinds, inUse, after.updatedAt(),
                after.id(), Limit.of(limit + 1));
        return PageResponse.of(rows, limit, this::toSummary, this::cursorAt);
    }

    @Override
    @Transactional
    public EvidenceResponse create(UUID ownerId, UUID goalId, String idempotencyKey, CreateEvidenceRequest request) {
        requireGoal(ownerId, goalId);
        CreateEvidenceRequest content = normalize(request);
        IdempotentRequest submission = new IdempotentRequest(ownerId, "createEvidence", idempotencyKey,
                List.of(goalId, content));
        return idempotency.execute(submission, EvidenceResponse.class, () -> saveEvidence(ownerId, goalId, content));
    }

    @Override
    @Transactional
    public EvidenceResponse update(UUID ownerId, UUID evidenceId, String ifMatch, UpdateEvidenceRequest request) {
        if (request.changesNothing()) {
            throw new InvalidInputException(ErrorCode.INVALID_INPUT);
        }
        Evidence evidence = evidenceItems.findForUpdate(evidenceId, ownerId).orElseThrow(NotFoundException::new);
        EntityTag.requireMatch(ifMatch, tagOf(evidence));
        EvidenceRevision current = evidence.getCurrentRevision();
        EvidenceResponse updated = moveTo(evidence, new EvidenceRevision(evidence, current.getRevisionNo() + 1,
                Texts.strip(request.title().orElse(current.getTitle())),
                request.text().orElse(current.getText()),
                Texts.strip(request.contribution().orElse(current.getContribution())),
                Texts.strip(request.sourceRef().orElse(current.getSourceRef())),
                request.referenceUrl().orElse(current.getReferenceUrl()),
                observedAt(request.observedAt(), current)));
        currentness.evidenceChanged(evidenceId);
        return updated;
    }

    @Override
    public EvidenceRevisionListResponse listRevisions(UUID ownerId, UUID evidenceId, String cursor, int limit) {
        RevisionPosition after = cursor == null ? null : cursors.decode(cursor, RevisionPosition.class);
        Evidence evidence = evidenceItems.findByIdAndOwnerId(evidenceId, ownerId).orElseThrow(NotFoundException::new);
        EvidenceRevision current = evidence.getCurrentRevision();
        int before = after == null ? current.getRevisionNo() + 1 : after.revisionNo();
        List<EvidenceRevision> rows = revisions.findPageBefore(ownerId, evidenceId, before, Limit.of(limit + 1));
        PageResponse<EvidenceRevisionResponse> page = PageResponse.of(rows, limit, mapper::toRevisionResponse,
                revision -> cursors.encode(new RevisionPosition(revision.getRevisionNo())));
        return new EvidenceRevisionListResponse(evidence.getId(), evidence.getSourceKind(), tagOf(evidence),
                current.getId(), page.items(), page.nextCursor());
    }

    private void requireGoal(UUID ownerId, UUID goalId) {
        if (!goals.existsByIdAndOwnerId(goalId, ownerId)) {
            throw new NotFoundException();
        }
    }

    private CreateEvidenceRequest normalize(CreateEvidenceRequest request) {
        return new CreateEvidenceRequest(request.sourceKind(), Texts.strip(request.title()), request.text(),
                Texts.strip(request.contribution()), Texts.strip(request.sourceRef()), request.referenceUrl(),
                request.observedAt());
    }

    private EvidenceResponse saveEvidence(UUID ownerId, UUID goalId, CreateEvidenceRequest content) {
        Evidence evidence = evidenceItems.save(new Evidence(ownerId, goalId, content.sourceKind()));
        return moveTo(evidence, new EvidenceRevision(evidence, 1, content.title(), content.text(),
                content.contribution(), content.sourceRef(), content.referenceUrl(), toDate(content.observedAt())));
    }

    private EvidenceResponse moveTo(Evidence evidence, EvidenceRevision revision) {
        evidence.moveTo(revisions.save(revision));
        evidenceItems.flush();
        return mapper.toResponse(evidence, tagOf(evidence));
    }

    private LocalDate observedAt(Change<String> change, EvidenceRevision current) {
        return change.present() ? toDate(change.value()) : current.getObservedAt();
    }

    private LocalDate toDate(String text) {
        return text == null ? null : LocalDate.parse(text);
    }

    private EvidenceSummaryResponse toSummary(EvidenceRow row) {
        return mapper.toSummaryResponse(row, EntityTag.of(row.id(), row.version()));
    }

    private String tagOf(Evidence evidence) {
        return EntityTag.of(evidence.getId(), evidence.getVersion());
    }

    private String cursorAt(EvidenceRow row) {
        return cursors.encode(new UpdatedAtPosition(row.updatedAt(), row.id()));
    }
}
