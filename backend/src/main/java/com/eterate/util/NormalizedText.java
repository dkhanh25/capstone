package com.eterate.util;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.eterate.common.dto.TextSegment;

public final class NormalizedText {

    private final String text;

    public NormalizedText(String raw) {
        this.text = Normalizer.normalize(raw.replaceAll("\\R", "\n"), Normalizer.Form.NFC);
    }

    public List<TextSegment> segments() {
        List<TextSegment> segments = new ArrayList<>();
        int start = 0;
        for (String line : text.split("\n", -1)) {
            int end = start + line.codePointCount(0, line.length());
            if (!line.isBlank()) {
                segments.add(new TextSegment(start, end, line));
            }
            start = end + 1;
        }
        return segments;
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
