package com.eterate.config;

import java.util.UUID;

import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

public class IdDeserializer extends StdDeserializer<UUID> {

    public IdDeserializer() {
        super(UUID.class);
    }

    @Override
    public UUID deserialize(JsonParser parser, DeserializationContext context) {
        if (!parser.hasToken(JsonToken.VALUE_STRING)) {
            return (UUID) context.handleUnexpectedToken(UUID.class, parser);
        }
        String text = parser.getString();
        try {
            return UUID.fromString(text);
        }
        catch (IllegalArgumentException ex) {
            throw context.weirdStringException(text, UUID.class, "not a UUID");
        }
    }
}
