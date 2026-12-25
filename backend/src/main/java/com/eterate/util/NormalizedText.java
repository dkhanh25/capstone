package com.eterate.util;

import java.text.Normalizer;
import java.util.Optional;

public final class NormalizedText {

    private final String text;

    public NormalizedText(String raw) {
        this.text = Normalizer.normalize(raw.replaceAll("\\R", "\n"), Normalizer.Form.NFC);
    }

    public Optional<String> excerpt(int start, int end) {
        if (start < 0 || end <= start || end > text.codePointCount(0, text.length())) {
            return Optional.empty();
        }
        int from = text.offsetByCodePoints(0, start);
        return Optional.of(text.substring(from, text.offsetByCodePoints(from, end - start)))
                .filter(excerpt -> !excerpt.isBlank());
    }
}
