package io.github.marinosagap.aade.mydata.model.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CountryCodeTest {

    @Test
    void hasAllCodes() {
        assertEquals(247, CountryCode.values().length);
    }

    @Test
    void exposesCode() {
        assertEquals("GR", CountryCode.GR.code());
    }

    @Test
    void everyConstantNameIsItsCode() {
        for (CountryCode country : CountryCode.values()) {
            assertEquals(country.name(), country.code());
        }
    }

    @Test
    void roundTrips() {
        assertSame(CountryCode.GR, CountryCode.fromCode("GR"));
    }

    @Test
    void rejectsUnknown() {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> CountryCode.fromCode("XX"));
        assertTrue(ex.getMessage().contains("XX"));
    }
}
