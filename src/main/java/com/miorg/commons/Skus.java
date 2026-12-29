package com.miorg.commons;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public final class Skus {

    private static final Pattern SEPARATORS = Pattern.compile("[\\s_.-]+");
    private static final Pattern VALID = Pattern.compile("[A-Z0-9]+(-[A-Z0-9]+)*");

    private Skus() {
    }

    public static String normalize(String sku) {
        Objects.requireNonNull(sku, "sku");
        String normalized = SEPARATORS.matcher(sku.strip().toUpperCase(Locale.ROOT)).replaceAll("-");
        int start = normalized.startsWith("-") ? 1 : 0;
        int end = normalized.endsWith("-") && normalized.length() > start ? normalized.length() - 1 : normalized.length();
        normalized = normalized.substring(start, end);
        if (!VALID.matcher(normalized).matches()) {
            throw new IllegalArgumentException("SKU inválido");
        }
        return normalized;
    }
}
