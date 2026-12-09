package com.miorg.commons;

import java.util.Objects;

/** Enmascarado de datos sensibles para logs y mensajes de error. */
public final class Masks {

    private static final int CARD_VISIBLE_DIGITS = 4;
    private static final int CARD_MIN_DIGITS = 12;

    private Masks() {
    }

    /**
     * Deja visible la primera letra del usuario y el dominio: {@code "juan.perez@mail.com"} → {@code "j*********@mail.com"}.
     *
     * @throws IllegalArgumentException si no es un correo con usuario y dominio
     */
    public static String email(String email) {
        Objects.requireNonNull(email, "email");
        int at = email.indexOf('@');
        if (at < 1 || at != email.lastIndexOf('@') || at == email.length() - 1) {
            throw new IllegalArgumentException("Correo inválido");
        }
        return email.charAt(0) + "*".repeat(at - 1) + email.substring(at);
    }

    /**
     * Deja visibles solo los últimos 4 dígitos: {@code "4111 1111 1111 1234"} → {@code "************1234"}.
     * Ignora espacios y guiones.
     *
     * @throws IllegalArgumentException si no tiene entre 12 y 19 dígitos
     */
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
