package com.eterate.service.impl;

import java.time.Clock;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.eterate.common.dto.CatalogVersionSnapshot;
import com.eterate.common.dto.CriterionContent;
import com.eterate.common.dto.IdempotentRequest;
import com.eterate.common.dto.VersionPosition;
import com.eterate.common.dto.request.CreateCriterionRequest;
import com.eterate.common.dto.request.CreateCriterionVersionRequest;
import com.eterate.common.dto.request.ReviewCriterionRequest;
import com.eterate.common.dto.response.CatalogVersionResponse;
import com.eterate.common.dto.response.FieldProblem;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.entity.Account;
import com.eterate.common.entity.Criterion;
import com.eterate.common.entity.CriterionReview;
import com.eterate.common.entity.CriterionVersion;
import com.eterate.common.enums.CriterionStatus;
import com.eterate.common.enums.ErrorCode;
import com.eterate.exception.BadRequestException;
import com.eterate.exception.ConflictException;
import com.eterate.exception.InvalidInputException;
import com.eterate.exception.NotFoundException;
import com.eterate.mapper.CriterionMapper;
import com.eterate.repository.AccountRepository;
import com.eterate.repository.CriterionRepository;
import com.eterate.repository.CriterionReviewRepository;
import com.eterate.repository.CriterionVersionRepository;
import com.eterate.service.CatalogAuthoringService;
import com.eterate.service.IdempotencyService;
import com.eterate.util.CursorCodec;
import com.eterate.util.EntityTag;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CatalogAuthoringServiceImpl implements CatalogAuthoringService {

    private final CriterionRepository criteria;
    private final CriterionVersionRepository versions;
    private final CriterionReviewRepository reviews;
    private final AccountRepository accounts;
    private final IdempotencyService idempotency;
    private final CriterionMapper mapper;
    private final CursorCodec cursors;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CatalogVersionResponse> list(CriterionStatus status, UUID criterionId, String cursor,
            int limit) {
        if (status == CriterionStatus.PERSONAL) {
            throw new BadRequestException();
        }
        VersionPosition before = cursor == null
                ? VersionPosition.START
                : cursors.decode(cursor, VersionPosition.class);
        Set<CriterionStatus> statuses = status == null ? EnumSet.allOf(CriterionStatus.class) : EnumSet.of(status);
        List<CriterionVersion> rows = versions.findCatalogBefore(statuses, criterionId, before.versionId(),
                Limit.of(limit + 1));
        return PageResponse.of(rows, limit, mapper::toCatalogResponse,
                version -> cursors.encode(new VersionPosition(version.getId())));
    }

    @Override
    @Transactional(readOnly = true)
    public CatalogVersionSnapshot get(UUID versionId) {
        return toSnapshot(versions.findShared(versionId).orElseThrow(NotFoundException::new));
    }

    @Override
    public CatalogVersionSnapshot create(UUID operatorId, String idempotencyKey, CreateCriterionRequest request) {
        requireDistinctRefs(request.content());
        IdempotentRequest submission = new IdempotentRequest(operatorId, "createCriterion", idempotencyKey, request);
        return idempotency.execute(submission, CatalogVersionSnapshot.class, () ->
                snapshot(versions.save(new CriterionVersion(saveCriterion(request.code()), 1, request.versionLabel(),
                        request.content()))));
    }

    @Override
    public CatalogVersionSnapshot addVersion(UUID operatorId, UUID criterionId, String idempotencyKey,
            CreateCriterionVersionRequest request) {
        requireDistinctRefs(request.content());
        Criterion criterion = criteria.findSharedForUpdate(criterionId).orElseThrow(NotFoundException::new);
        IdempotentRequest submission = new IdempotentRequest(operatorId, "createCriterionVersion", idempotencyKey,
                List.of(criterionId, request));
        return idempotency.execute(submission, CatalogVersionSnapshot.class, () -> {
            if (versions.existsByCriterionIdAndVersionLabel(criterionId, request.versionLabel())) {
                throw new ConflictException(ErrorCode.CATALOG_IDENTITY_EXISTS);
            }
            return snapshot(versions.save(new CriterionVersion(criterion,
                    versions.findLastVersionNo(criterionId) + 1, request.versionLabel(), request.content())));
        });
    }

    @Override
    public CatalogVersionSnapshot update(UUID versionId, String ifMatch, CriterionContent content) {
        requireDistinctRefs(content);
        CriterionVersion version = findForUpdate(versionId);
        requireCurrent(version, ifMatch, CriterionStatus.DRAFT);
        version.replaceContent(content);
        return snapshot(version);
    }

    @Override
    public CatalogVersionSnapshot review(UUID operatorId, UUID versionId, String ifMatch, String idempotencyKey,
            ReviewCriterionRequest request) {
        CriterionVersion version = findForUpdate(versionId);
        IdempotentRequest submission = new IdempotentRequest(operatorId, "reviewCriterionDraft", idempotencyKey,
                List.of(versionId, request));
        return idempotency.execute(submission, CatalogVersionSnapshot.class, () -> {
            requireCurrent(version, ifMatch, CriterionStatus.DRAFT);
            Account reviewer = accounts.findById(operatorId).orElseThrow();
            version.acceptReview(reviews.save(new CriterionReview(version, reviewer, request.reviewerRole(),
                    request.outcome(), request.note())));
            return snapshot(version);
        });
    }

    @Override
    public CatalogVersionSnapshot publish(UUID versionId, String ifMatch, String reviewId) {
        CriterionVersion version = findForUpdate(versionId);
        requireCurrent(version, ifMatch, CriterionStatus.DRAFT);
        requireComplete(version);
        if (!version.isApprovedBy(reviewId)) {
            throw new ConflictException(ErrorCode.CATALOG_REVIEW_REQUIRED);
        }
        version.publish(clock.instant());
        return snapshot(version);
    }

    @Override
    public CatalogVersionSnapshot retire(UUID versionId, String ifMatch) {
        CriterionVersion version = findForUpdate(versionId);
        requireCurrent(version, ifMatch, CriterionStatus.PUBLISHED);
        version.retire(clock.instant());
        return snapshot(version);
    }

    private Criterion saveCriterion(String code) {
        try {
            return criteria.saveAndFlush(new Criterion(code));
        }
        catch (DataIntegrityViolationException ex) {
            throw new ConflictException(ErrorCode.CATALOG_IDENTITY_EXISTS);
        }
    }

    private CriterionVersion findForUpdate(UUID versionId) {
        return versions.findSharedForUpdate(versionId).orElseThrow(NotFoundException::new);
    }

    private void requireCurrent(CriterionVersion version, String ifMatch, CriterionStatus expected) {
        EntityTag.requireMatch(ifMatch, tagOf(version));
        if (version.getStatus() != expected) {
            throw new ConflictException(ErrorCode.INVALID_TRANSITION);
        }
    }

    private void requireDistinctRefs(CriterionContent content) {
        Set<String> refs = new HashSet<>();
        for (int i = 0; i < content.conditions().size(); i++) {
            if (!refs.add(content.conditions().get(i).ref())) {
                throw new InvalidInputException(ErrorCode.INVALID_CRITERION,
                        new FieldProblem("#/content/conditions/" + i + "/ref", "must not repeat"));
            }
        }
    }

    private void requireComplete(CriterionVersion version) {
        List<FieldProblem> missing = new ArrayList<>();
        requireValue(missing, "domain", version.getDomain());
        requireValue(missing, "taskDepth", version.getTaskDepth());
        requireValue(missing, "goalContext", version.getGoalContext());
        requireItem(missing, "conditions", version.getConditions());
        requireValue(missing, "acceptedEvidence", version.getAcceptedEvidence());
        requireValue(missing, "inferenceLimits", version.getInferenceLimits());
        requireValue(missing, "supportAnchors", version.getSupportAnchors());
        requireItem(missing, "examples", version.getExamples());
        requireItem(missing, "sources", version.getSources());
        requireValue(missing, "adaptationRationale", version.getAdaptationRationale());
        if (!missing.isEmpty()) {
            throw new InvalidInputException(ErrorCode.INVALID_CRITERION, missing.toArray(FieldProblem[]::new));
        }
    }

    private void requireValue(List<FieldProblem> missing, String field, Object value) {
        if (value == null) {
            missing.add(new FieldProblem("#/content/" + field, "is required to publish"));
        }
    }

    private void requireItem(List<FieldProblem> missing, String field, List<?> items) {
        if (items.isEmpty()) {
            missing.add(new FieldProblem("#/content/" + field, "needs at least one item to publish"));
        }
    }

    private CatalogVersionSnapshot snapshot(CriterionVersion version) {
        versions.flush();
        return toSnapshot(version);
    }

    private CatalogVersionSnapshot toSnapshot(CriterionVersion version) {
        return new CatalogVersionSnapshot(tagOf(version), mapper.toCatalogResponse(version));
    }

    private String tagOf(CriterionVersion version) {
        return EntityTag.of(version.getId(), version.getVersion());
    }
}
