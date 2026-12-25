package com.eterate.controller;

import com.eterate.common.constants.ApiPaths;
import com.eterate.common.constants.Paging;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.dto.response.PublishedCriterionResponse;
import com.eterate.service.CatalogService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.V1 + "/catalog/criteria")
public class CatalogController {

    private final CatalogService catalog;

    @GetMapping
    public PageResponse<PublishedCriterionResponse> listPublished(
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = Paging.DEFAULT_LIMIT) @Min(1) @Max(Paging.MAX_LIMIT) int limit) {
        return catalog.listPublished(cursor, limit);
    }
}
