package com.eterate.common.dto;

import com.eterate.common.dto.response.CatalogVersionResponse;

public record CatalogVersionSnapshot(String etag, CatalogVersionResponse version) {
}
