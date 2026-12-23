package com.eterate.util;

import java.util.UUID;

import com.eterate.common.enums.ErrorCode;
import com.eterate.exception.ApiException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;

class EntityTagTests {

    private final UUID id = UUID.randomUUID();

    @Test
    void currentTagMatches() {
        assertThatNoException().isThrownBy(() -> EntityTag.requireMatch(EntityTag.of(id, 3), EntityTag.of(id, 3)));
    }

    @Test
    void olderOrUnknownTagIsStale() {
        expect(ErrorCode.STALE_REVISION, EntityTag.of(id, 2));
        expect(ErrorCode.STALE_REVISION, "\"other\"");
    }

    @Test
    void malformedTagIsAnInvalidRequest() {
        expect(ErrorCode.INVALID_REQUEST, "*");
        expect(ErrorCode.INVALID_REQUEST, "W/\"x\"");
    }

    private void expect(ErrorCode code, String ifMatch) {
        assertThatExceptionOfType(ApiException.class)
                .isThrownBy(() -> EntityTag.requireMatch(ifMatch, EntityTag.of(id, 3)))
                .returns(code, ApiException::getErrorCode);
    }
}
