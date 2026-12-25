package com.eterate.common.dto.response;

import java.util.List;
import java.util.function.Function;

public record PageResponse<T>(List<T> items, String nextCursor) {

    public static <R, T> PageResponse<T> of(List<R> rows, int limit, Function<R, T> toItem, Function<R, String> toCursor) {
        boolean hasMore = rows.size() > limit;
        List<R> page = hasMore ? rows.subList(0, limit) : rows;
        String nextCursor = hasMore ? toCursor.apply(page.getLast()) : null;
        return new PageResponse<>(page.stream().map(toItem).toList(), nextCursor);
    }
}
