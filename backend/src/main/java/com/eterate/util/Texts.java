package com.eterate.util;

public final class Texts {

    private Texts() {
    }

    public static String strip(String text) {
        return text == null ? null : text.strip();
    }
}
