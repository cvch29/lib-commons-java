package com.miorg.commons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SlugsTest {

    @ParameterizedTest
    @CsvSource({
        "'Cuenta Ahorro Ñandú 2026', cuenta-ahorro-nandu-2026",
        "'  --Hola,   Mundo!--  ', hola-mundo",
        "'ÁÉÍÓÚ áéíóú', aeiou-aeiou",
        "'ya-es-slug', ya-es-slug",
        "'***', ''",
    })
    void slugify(String input, String expected) {
        assertEquals(expected, Slugs.slugify(input));
    }

    @Test
    void rejectsNull() {
        assertThrows(NullPointerException.class, () -> Slugs.slugify(null));
    }
}
