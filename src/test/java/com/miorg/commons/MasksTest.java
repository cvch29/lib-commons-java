package com.miorg.commons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MasksTest {

    @Test
    void masksEmail() {
        assertEquals("j*********@mail.com", Masks.email("juan.perez@mail.com"));
        assertEquals("a@x.pe", Masks.email("a@x.pe"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"sin-arroba", "@mail.com", "a@b@c.com", "usuario@"})
    void rejectsInvalidEmail(String email) {
        assertThrows(IllegalArgumentException.class, () -> Masks.email(email));
    }

    @Test
    void masksCard() {
        assertEquals("************1234", Masks.card("4111 1111 1111 1234"));
        assertEquals("************9876", Masks.card("5500-0000-0000-9876"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234", "4111 1111 1111 12a4", "12345678901234567890"})
    void rejectsInvalidCard(String number) {
        assertThrows(IllegalArgumentException.class, () -> Masks.card(number));
    }

    @Test
    void rejectsNull() {
        assertThrows(NullPointerException.class, () -> Masks.email(null));
        assertThrows(NullPointerException.class, () -> Masks.card(null));
    }
}
