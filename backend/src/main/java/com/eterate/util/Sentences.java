package com.eterate.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Sentences {

    private static final Pattern END = Pattern.compile("([.…!?])[\"”’)\\]]*\\s+(?=(\\S))");
    private static final Pattern WORDS = Pattern.compile("\\w+\\W+\\w", Pattern.UNICODE_CHARACTER_CLASS);
    private static final Pattern ABBREVIATION = Pattern.compile(
            "\\b(v\\.v|vd|tp|ts|ths|gs|pgs|mr|dr|e\\.g|i\\.e|etc|vs|no)\\.$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.UNICODE_CHARACTER_CLASS);

    private Sentences() {
    }

    public static List<String> split(String line) {
        List<String> parts = new ArrayList<>();
        int start = 0;
        Matcher end = END.matcher(line);
        while (end.find()) {
            if (closesSentence(line.substring(start, end.end()).strip(), end.group(1), end.group(2))) {
                parts.add(line.substring(start, end.end()));
                start = end.end();
            }
        }
        parts.add(line.substring(start));
        return parts;
    }

    private static boolean closesSentence(String text, String mark, String next) {
        boolean operator = !".…".contains(mark) && Character.isLowerCase(next.codePointAt(0));
        return !operator && WORDS.matcher(text).find() && !ABBREVIATION.matcher(text).find();
    }
}
