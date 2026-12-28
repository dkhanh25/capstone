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
            for (String sentence : Sentences.split(line)) {
                String content = sentence.stripTrailing();
                if (!content.isEmpty()) {
                    segments.add(new TextSegment(start, start + length(content), content));
                }
                start += length(sentence);
            }
            start++;
        }
        return segments;
    }

    private int length(String part) {
        return part.codePointCount(0, part.length());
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
