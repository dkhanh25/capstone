package com.eterate.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.eterate.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
class JsonConfigTests {

    record Sample(String text, Integer number) {
    }

    @Autowired
    JsonMapper json;

    @Test
    void exactTypesAreRead() {
        assertThat(json.readValue("{\"text\":\"5\",\"number\":15}", Sample.class)).isEqualTo(new Sample("5", 15));
    }

    @ParameterizedTest
    @ValueSource(strings = { "{\"text\":5}", "{\"text\":1.5}", "{\"text\":true}", "{\"number\":\"15\"}",
            "{\"number\":15.5}" })
    void otherTypesAreNotConverted(String body) {
        assertThatExceptionOfType(DatabindException.class).isThrownBy(() -> json.readValue(body, Sample.class));
    }
}
