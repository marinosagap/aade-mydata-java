package io.github.marinosagap.aade.mydata.xml;

import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationType;
import io.github.marinosagap.aade.mydata.model.enums.VatCategory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScalarCodecTest {

    @Test
    void scalarTypesAreRecognised() {
        assertTrue(ScalarCodec.isScalar(String.class));
        assertTrue(ScalarCodec.isScalar(BigDecimal.class));
        assertTrue(ScalarCodec.isScalar(Integer.class));
        assertTrue(ScalarCodec.isScalar(Long.class));
        assertTrue(ScalarCodec.isScalar(Boolean.class));
        assertTrue(ScalarCodec.isScalar(LocalDate.class));
        assertTrue(ScalarCodec.isScalar(LocalTime.class));
        assertTrue(ScalarCodec.isScalar(LocalDateTime.class));
        assertTrue(ScalarCodec.isScalar(VatCategory.class));
        assertFalse(ScalarCodec.isScalar(InvoiceHeaderView.class));
    }

    @Test
    void decimalsKeepTheirScale() {
        assertEquals("0.10", ScalarCodec.format(new BigDecimal("0.10")));
    }

    @Test
    void largeDecimalsAreNeverScientific() {
        assertEquals("1000000", ScalarCodec.format(new BigDecimal("1000000")));
    }

    @Test
    void datesUseTheIsoCalendarFormat() {
        assertEquals("2026-10-19", ScalarCodec.format(LocalDate.of(2026, 10, 19)));
    }

    @Test
    void timesAlwaysCarrySeconds() {
        assertEquals("10:15:00", ScalarCodec.format(LocalTime.of(10, 15)));
        assertEquals("10:15:30.123", ScalarCodec.format(LocalTime.of(10, 15, 30, 123_000_000)));
    }

    @Test
    void dateTimesAlwaysCarrySeconds() {
        assertEquals("2026-10-19T10:15:00", ScalarCodec.format(LocalDateTime.of(2026, 10, 19, 10, 15)));
    }

    @Test
    void booleansUseLowerCaseText() {
        assertEquals("true", ScalarCodec.format(true));
        assertEquals("false", ScalarCodec.format(false));
    }

    @Test
    void numbersUseDecimalText() {
        assertEquals("42", ScalarCodec.format(42));
        assertEquals("42", ScalarCodec.format(42L));
    }

    @Test
    void enumsUseTheirWireCode() {
        assertEquals("1", ScalarCodec.format(VatCategory.STANDARD_24));
        assertEquals("E3_561_001", ScalarCodec.format(IncomeClassificationType.E3_561_001));
    }

    @Test
    void stringsAreNotTouched() {
        assertEquals("  keep  ", ScalarCodec.parse(String.class, "  keep  "));
    }

    @Test
    void decimalsAreParsedVerbatim() {
        assertEquals(new BigDecimal("0.10"), ScalarCodec.parse(BigDecimal.class, "0.10"));
    }

    @Test
    void numbersAndFlagsAreParsed() {
        assertEquals(42, ScalarCodec.parse(Integer.class, "42"));
        assertEquals(42L, ScalarCodec.parse(Long.class, "42"));
        assertEquals(Boolean.TRUE, ScalarCodec.parse(Boolean.class, "true"));
        assertEquals(Boolean.TRUE, ScalarCodec.parse(Boolean.class, "1"));
        assertEquals(Boolean.FALSE, ScalarCodec.parse(Boolean.class, "0"));
    }

    @Test
    void unknownFlagTextIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> ScalarCodec.parse(Boolean.class, "yes"));
    }

    @Test
    void dateAndTimesAreParsed() {
        assertEquals(LocalDate.of(2026, 10, 19), ScalarCodec.parse(LocalDate.class, "2026-10-19"));
        assertEquals(LocalTime.of(10, 15, 30), ScalarCodec.parse(LocalTime.class, "10:15:30"));
        assertEquals(LocalDateTime.of(2026, 10, 19, 10, 15, 30),
                ScalarCodec.parse(LocalDateTime.class, "2026-10-19T10:15:30"));
    }

    @Test
    void timesWithAnOffsetKeepTheWallClockDigits() {
        // AADE writes xs:time with a UTC designator and seven fractional digits.
        assertEquals(LocalTime.of(6, 50), ScalarCodec.parse(LocalTime.class, "06:50:00.0000000Z"));
        assertEquals(LocalTime.of(6, 50), ScalarCodec.parse(LocalTime.class, "06:50:00+03:00"));
    }

    @Test
    void enumsAreParsedFromTheirWireCode() {
        assertEquals(VatCategory.STANDARD_24, ScalarCodec.parse(VatCategory.class, "1"));
        assertEquals(IncomeClassificationType.E3_561_001,
                ScalarCodec.parse(IncomeClassificationType.class, "E3_561_001"));
    }

    @Test
    void unknownEnumCodeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> ScalarCodec.parse(VatCategory.class, "99"));
    }

    /** A non-scalar type used to check {@link ScalarCodec#isScalar(Class)}. */
    private record InvoiceHeaderView(String series) {
    }
}
