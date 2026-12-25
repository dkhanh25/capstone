package com.eterate.config;

import java.util.UUID;

import com.eterate.common.dto.Change;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.type.LogicalType;

@Configuration
public class JsonConfig {

    @Bean
    public JsonMapperBuilderCustomizer rejectNonTextForText() {
        return builder -> builder.withCoercionConfig(LogicalType.Textual, text -> text
                .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail));
    }

    @Bean
    public JsonMapperBuilderCustomizer readContractTypes() {
        return builder -> builder.addModule(new SimpleModule("contract-types")
                .addDeserializer(UUID.class, new IdDeserializer())
                .addDeserializer(Change.class, new ChangeDeserializer()));
    }
}
