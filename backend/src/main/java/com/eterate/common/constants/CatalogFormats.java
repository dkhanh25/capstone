package com.eterate.common.constants;

public final class CatalogFormats {

    public static final String CODE = "[A-Z][A-Z0-9-]{2,31}";
    public static final String VERSION_LABEL = "[0-9]+(\\.[0-9]+)*";
    public static final String CONDITION_REF = "[A-Za-z0-9_-]+";

    private CatalogFormats() {
    }
}
