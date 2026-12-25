package com.eterate.service;

import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.dto.response.PublishedCriterionResponse;

public interface CatalogService {

    PageResponse<PublishedCriterionResponse> listPublished(String cursor, int limit);
}
