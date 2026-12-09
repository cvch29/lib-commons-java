package com.miorg.commons;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/** Conversión de texto libre a slugs ASCII aptos para URLs e identificadores. */
public final class Slugs {

    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final Pattern NON_ALNUM = Pattern.compile("[^a-z0-9]+");

    private Slugs() {
    }

    /**
     * Convierte {@code text} en un slug: minúsculas, sin tildes y con {@code -} entre palabras.
     * Ejemplo: {@code "Cuenta Ahorro Ñandú 2026"} → {@code "cuenta-ahorro-nandu-2026"}.
     *
     * @throws NullPointerException si {@code text} es null
     */
    public static String slugify(String text) {
        Objects.requireNonNull(text, "text");
        String ascii = DIACRITICS.matcher(Normalizer.normalize(text, Normalizer.Form.NFD)).replaceAll("");
        String slug = NON_ALNUM.matcher(ascii.toLowerCase(Locale.ROOT)).replaceAll("-");
        int start = 0;
        int end = slug.length();
        while (start < end && slug.charAt(start) == '-') {
            start++;
        }
        while (end > start && slug.charAt(end - 1) == '-') {
            end--;
        }
        return slug.substring(start, end);
    }
}
