package com.eterate.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import com.eterate.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.json.JsonMapper;

class CursorCodecTests {

    record Position(String name, int number) {
    }

    private final CursorCodec cursors = new CursorCodec(new JsonMapper());

    @Test
    void positionSurvivesARoundTrip() {
        Position position = new Position("Kiểm thử", 3);

        assertThat(cursors.decode(cursors.encode(position), Position.class)).isEqualTo(position);
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "%%%", "abc" })
    void textThatIsNotACursorIsRejected(String cursor) {
        expectRejected(cursor);
    }

    @ParameterizedTest
    @ValueSource(strings = { "{}", "null", "{\"name\":null,\"number\":1}", "{\"name\":\"a\",\"number\":\"x\"}" })
    void cursorWithoutACompletePositionIsRejected(String content) {
        expectRejected(Base64.getUrlEncoder().encodeToString(content.getBytes(StandardCharsets.UTF_8)));
    }

    private void expectRejected(String cursor) {
        assertThatExceptionOfType(BadRequestException.class)
                .isThrownBy(() -> cursors.decode(cursor, Position.class));
    }
}
