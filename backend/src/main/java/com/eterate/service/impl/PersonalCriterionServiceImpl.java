package com.eterate.service.impl;

import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import com.eterate.common.dto.IdempotentRequest;
import com.eterate.common.dto.PersonalContent;
import com.eterate.common.dto.VersionPosition;
import com.eterate.common.dto.request.CreatePersonalCriterionRequest;
import com.eterate.common.dto.request.CreatePersonalCriterionVersionRequest;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.dto.response.PersonalCriterionResponse;
import com.eterate.common.dto.response.PersonalCriterionVersionResponse;
import com.eterate.common.entity.Criterion;
import com.eterate.common.entity.CriterionVersion;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.PersonalCriterionState;
import com.eterate.exception.ConflictException;
import com.eterate.exception.NotFoundException;
import com.eterate.mapper.PersonalCriterionMapper;
import com.eterate.repository.CriterionRepository;
import com.eterate.repository.CriterionVersionRepository;
import com.eterate.service.IdempotencyService;
import com.eterate.service.PersonalCriterionService;
import com.eterate.util.CursorCodec;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PersonalCriterionServiceImpl implements PersonalCriterionService {

    private final CriterionRepository criteria;
    private final CriterionVersionRepository versions;
    private final IdempotencyService idempotency;
    private final PersonalCriterionMapper mapper;
    private final CursorCodec cursors;
    private final Clock clock;

    @Override
    public PageResponse<PersonalCriterionResponse> list(UUID ownerId, PersonalCriterionState state, String cursor,
            int limit) {
        List<CriterionVersion> rows = versions.findLatestPersonal(ownerId, state != PersonalCriterionState.ARCHIVED,
                state != PersonalCriterionState.ACTIVE, positionAt(cursor), Limit.of(limit + 1));
        return PageResponse.of(rows, limit, mapper::toResponse, this::cursorAt);
    }

    @Override
    @Transactional
    public PersonalCriterionVersionResponse create(UUID ownerId, String idempotencyKey,
            CreatePersonalCriterionRequest request) {
        PersonalContent content = request.content();
        IdempotentRequest submission = new IdempotentRequest(ownerId, "createPersonalCriterion", idempotencyKey,
                content);
        return idempotency.execute(submission, PersonalCriterionVersionResponse.class,
                () -> save(criteria.save(new Criterion(ownerId)), 1, content));
    }

    @Override
    public PageResponse<PersonalCriterionVersionResponse> listVersions(UUID ownerId, UUID criterionId, String cursor,
            int limit) {
        if (!criteria.existsByIdAndOwnerId(criterionId, ownerId)) {
            throw new NotFoundException();
        }
        List<CriterionVersion> rows = versions.findPageOf(criterionId, positionAt(cursor), Limit.of(limit + 1));
        return PageResponse.of(rows, limit, mapper::toVersionResponse, this::cursorAt);
    }

    @Override
    @Transactional
    public PersonalCriterionVersionResponse addVersion(UUID ownerId, UUID criterionId, String idempotencyKey,
            CreatePersonalCriterionVersionRequest request) {
        Criterion criterion = findForUpdate(ownerId, criterionId);
        PersonalContent content = request.content();
        IdempotentRequest submission = new IdempotentRequest(ownerId, "createPersonalCriterionVersion", idempotencyKey,
                List.of(criterionId, request.expectedVersionId(), content));
        return idempotency.execute(submission, PersonalCriterionVersionResponse.class, () -> {
            if (criterion.getState() == PersonalCriterionState.ARCHIVED) {
                throw new ConflictException(ErrorCode.INVALID_TRANSITION);
            }
            CriterionVersion latest = versions.findLatest(criterionId);
            if (!latest.getId().equals(request.expectedVersionId())) {
                throw new ConflictException(ErrorCode.CRITERION_CHANGED);
            }
            return save(criterion, latest.getVersionNo() + 1, content);
        });
    }

    @Override
    @Transactional
    public PersonalCriterionResponse archive(UUID ownerId, UUID criterionId) {
        Criterion criterion = findForUpdate(ownerId, criterionId);
        criterion.archive(clock.instant().truncatedTo(ChronoUnit.MICROS));
        return mapper.toResponse(versions.findLatest(criterionId));
    }

    private Criterion findForUpdate(UUID ownerId, UUID criterionId) {
        return criteria.findOwnedForUpdate(criterionId, ownerId).orElseThrow(NotFoundException::new);
    }

    private PersonalCriterionVersionResponse save(Criterion criterion, int versionNo, PersonalContent content) {
        return mapper.toVersionResponse(versions.saveAndFlush(new CriterionVersion(criterion, versionNo, content)));
    }

    private UUID positionAt(String cursor) {
        VersionPosition position = cursor == null
                ? VersionPosition.START
                : cursors.decode(cursor, VersionPosition.class);
        return position.versionId();
    }

    private String cursorAt(CriterionVersion version) {
        return cursors.encode(new VersionPosition(version.getId()));
    }
}
