package com.eterate.common.dto;

public record Change<T>(boolean present, T value) {

    public static <T> Change<T> absent() {
        return new Change<>(false, null);
    }

    public static <T> Change<T> to(T value) {
        return new Change<>(true, value);
    }

    public T orElse(T current) {
        return present ? value : current;
    }
}
