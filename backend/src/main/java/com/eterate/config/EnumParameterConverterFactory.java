package com.eterate.config;

import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;
import tools.jackson.databind.json.JsonMapper;

@RequiredArgsConstructor
public class EnumParameterConverterFactory implements ConverterFactory<String, Enum<?>> {

    private final JsonMapper json;

    @Override
    public <T extends Enum<?>> Converter<String, T> getConverter(Class<T> targetType) {
        return text -> json.convertValue(text, targetType);
    }
}
