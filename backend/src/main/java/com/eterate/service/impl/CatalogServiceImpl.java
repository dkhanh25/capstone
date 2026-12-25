package com.eterate.service.impl;

import java.util.List;

import com.eterate.common.dto.CriterionPosition;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.dto.response.PublishedCriterionResponse;
import com.eterate.common.entity.CriterionVersion;
import com.eterate.mapper.CriterionMapper;
import com.eterate.repository.CriterionVersionRepository;
import com.eterate.service.CatalogService;
import com.eterate.util.CursorCodec;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogServiceImpl implements CatalogService {

    private final CriterionVersionRepository versions;
    private final CriterionMapper mapper;
    private final CursorCodec cursors;

    @Override
    public PageResponse<PublishedCriterionResponse> listPublished(String cursor, int limit) {
        CriterionPosition after = cursor == null
                ? CriterionPosition.START
                : cursors.decode(cursor, CriterionPosition.class);
        List<CriterionVersion> rows = versions.findPublishedAfter(after.code(), after.versionNo(), Limit.of(limit + 1));
        return PageResponse.of(rows, limit, mapper::toPublishedResponse, this::cursorAt);
    }

    private String cursorAt(CriterionVersion version) {
        return cursors.encode(new CriterionPosition(version.getCriterion().getCode(), version.getVersionNo()));
    }
}
