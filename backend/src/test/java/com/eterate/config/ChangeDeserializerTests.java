package com.eterate.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import com.eterate.common.dto.Change;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

class ChangeDeserializerTests {

    record Patch(Change<String> text, Change<List<Integer>> numbers) {
    }

    private final JsonMapper json = JsonMapper.builder()
            .addModule(new SimpleModule().addDeserializer(Change.class, new ChangeDeserializer())).build();

    @Test
    void omittedFieldIsAbsent() {
        assertThat(read("{}")).isEqualTo(new Patch(Change.absent(), Change.absent()));
    }

    @Test
    void nullIsAChangeToNull() {
        assertThat(read("{\"text\":null}")).isEqualTo(new Patch(Change.to(null), Change.absent()));
    }

    @Test
    void valueKeepsItsType() {
        assertThat(read("{\"text\":\"a\",\"numbers\":[1,2]}"))
                .isEqualTo(new Patch(Change.to("a"), Change.to(List.of(1, 2))));
    }

    private Patch read(String body) {
        return json.readValue(body, Patch.class);
    }
}
