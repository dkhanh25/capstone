package com.eterate.util;

import java.util.Base64;
import java.util.Optional;

import com.eterate.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
public class CursorCodec {

    private final JsonMapper json;

    public String encode(Object position) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(json.writeValueAsBytes(position));
    }

    public <T> T decode(String cursor, Class<T> positionType) {
        try {
            T position = json.readerFor(positionType)
                    .with(DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES)
                    .readValue(Base64.getUrlDecoder().decode(cursor));
            return Optional.ofNullable(position).orElseThrow(BadRequestException::new);
        }
        catch (IllegalArgumentException | JacksonException ex) {
            throw new BadRequestException();
        }
    }
}
