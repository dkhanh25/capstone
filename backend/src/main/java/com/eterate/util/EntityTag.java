package com.eterate.util;

import java.util.UUID;
import java.util.regex.Pattern;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.exception.BadRequestException;
import com.eterate.exception.StaleRevisionException;

public final class EntityTag {

    private static final Pattern FORMAT = Pattern.compile(ApiHeaders.ENTITY_TAG_PATTERN);

    private EntityTag() {
    }

    public static String of(UUID id, long version) {
        return "\"" + id + "-" + version + "\"";
    }

    public static void requireMatch(String ifMatch, String current) {
        if (!FORMAT.matcher(ifMatch).matches()) {
            throw new BadRequestException();
        }
        if (!ifMatch.equals(current)) {
            throw new StaleRevisionException();
        }
    }
}
