package com.miorg.commons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class SkusTest {

    @ParameterizedTest
    @CsvSource({
        "'sku-001', SKU-001",
        "'  sku 001 ', SKU-001",
        "'Sku__001', SKU-001",
        "'-ab.12-', AB-12",
        "'SKU-002', SKU-002",
    })
    void normalize(String input, String expected) {
        assertEquals(expected, Skus.normalize(input));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "---", "SKU#1", "ñu-1"})
    void rejectsInvalid(String input) {
        assertThrows(IllegalArgumentException.class, () -> Skus.normalize(input));
    }

    @Test
    void rejectsNull() {
        assertThrows(NullPointerException.class, () -> Skus.normalize(null));
    }
}
