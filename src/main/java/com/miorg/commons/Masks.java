package com.miorg.commons;

import java.util.Objects;

public final class Masks {

    private static final int CARD_VISIBLE_DIGITS = 4;
    private static final int CARD_MIN_DIGITS = 12;

    private Masks() {
    }

    public static String email(String email) {
        Objects.requireNonNull(email, "email");
        int at = email.indexOf('@');
        if (at < 1 || at != email.lastIndexOf('@') || at == email.length() - 1) {
            throw new IllegalArgumentException("Correo inválido");
        }
        return email.charAt(0) + "*".repeat(at - 1) + email.substring(at);
    }

    public static String card(String number) {
        Objects.requireNonNull(number, "number");
        String digits = number.replaceAll("[\\s-]", "");
        if (!digits.matches("\\d{" + CARD_MIN_DIGITS + ",19}")) {
            throw new IllegalArgumentException("Número de tarjeta inválido");
        }
        int hidden = digits.length() - CARD_VISIBLE_DIGITS;
        return "*".repeat(hidden) + digits.substring(hidden);
    }
}
