package io.github.marinosagap.aade.mydata.model.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CurrencyCodeTest {

    @Test
    void hasAllCodes() {
        assertEquals(166, CurrencyCode.values().length);
    }

    @Test
    void exposesCode() {
        assertEquals("EUR", CurrencyCode.EUR.code());
    }

    @Test
    void everyConstantNameIsItsCode() {
        for (CurrencyCode currency : CurrencyCode.values()) {
            assertEquals(currency.name(), currency.code());
        }
    }

    @Test
    void roundTrips() {
        assertSame(CurrencyCode.EUR, CurrencyCode.fromCode("EUR"));
    }

    @Test
    void rejectsUnknown() {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> CurrencyCode.fromCode("XXX"));
        assertTrue(ex.getMessage().contains("XXX"));
    }
}
