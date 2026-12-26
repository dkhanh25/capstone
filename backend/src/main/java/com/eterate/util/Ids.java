package com.eterate.util;

import java.util.Optional;
import java.util.UUID;

public final class Ids {

    private Ids() {
    }

    public static Optional<UUID> parse(String id) {
        try {
            return Optional.of(UUID.fromString(id));
        }
        catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
