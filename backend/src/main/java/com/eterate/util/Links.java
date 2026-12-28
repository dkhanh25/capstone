package com.eterate.util;

import java.util.regex.Pattern;

public final class Links {

    private static final Pattern LINK = Pattern.compile("https?://|\\bwww\\.", Pattern.CASE_INSENSITIVE);

    private Links() {
    }

    public static boolean appearIn(String text) {
        return LINK.matcher(text).find();
    }
}
