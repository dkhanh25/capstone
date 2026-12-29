package com.eterate.common.dto;

import java.util.UUID;

public record VersionPosition(UUID versionId) {

    public static final VersionPosition START = new VersionPosition(new UUID(-1L, -1L));
}
