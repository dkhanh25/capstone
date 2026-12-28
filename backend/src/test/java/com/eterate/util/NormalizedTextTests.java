package com.eterate.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import com.eterate.common.dto.TextSegment;
import org.junit.jupiter.api.Test;

class NormalizedTextTests {

    @Test
    void everyNonBlankLineIsASegmentWithCharacterOffsets() {
        NormalizedText text = new NormalizedText("\uD83D\uDE00 cafe\u0301\r\n \t\n\n  hai\rba\n");

        List<TextSegment> segments = text.segments();

        assertThat(segments).containsExactly(new TextSegment(0, 6, "\uD83D\uDE00 caf\u00e9"),
                new TextSegment(11, 16, "  hai"), new TextSegment(17, 19, "ba"));
        for (TextSegment segment : segments) {
            assertThat(text.excerpt(segment.start(), segment.end())).contains(segment.text());
        }
    }

    @Test
    void eachSentenceOfALineIsItsOwnSegment() {
        NormalizedText text = new NormalizedText("  Gửi 0 \uD83D\uDE00.  Từ chối 0. \nHết.");

        List<TextSegment> segments = text.segments();

        assertThat(segments).containsExactly(new TextSegment(0, 10, "  Gửi 0 \uD83D\uDE00."),
                new TextSegment(12, 22, "Từ chối 0."), new TextSegment(24, 28, "Hết."));
        for (TextSegment segment : segments) {
            assertThat(text.excerpt(segment.start(), segment.end())).contains(segment.text());
        }
    }

    @Test
    void blankTextHasNoSegments() {
        assertThat(new NormalizedText(" \n\t").segments()).isEmpty();
    }
}
