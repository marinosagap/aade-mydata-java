package io.github.marinosagap.aade.mydata.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class InvoiceSummaryTest {

    @Test
    void componentNamesMatchXsdOrder() {
        assertArrayEquals(new String[]{
                "totalNetValue", "totalVatAmount", "totalWithheldAmount", "totalFeesAmount",
                "totalStampDutyAmount", "totalOtherTaxesAmount", "totalDeductionsAmount",
                "totalGrossValue"}, AddressTest.names(InvoiceSummary.class));
    }

    @Test
    void componentTypesAreAllBigDecimal() {
        assertArrayEquals(new Class<?>[]{
                BigDecimal.class, BigDecimal.class, BigDecimal.class, BigDecimal.class,
                BigDecimal.class, BigDecimal.class, BigDecimal.class, BigDecimal.class},
                AddressTest.types(InvoiceSummary.class));
    }

    @Test
    void preservesBigDecimalScale() {
        var a = new InvoiceSummary(new BigDecimal("1.0"), null, null, null, null, null, null, null);
        var b = new InvoiceSummary(new BigDecimal("1.00"), null, null, null, null, null, null, null);
        assertEquals(0, a.totalNetValue().compareTo(b.totalNetValue()));
        assertNotEquals(a, b); // records use BigDecimal.equals, which is scale-sensitive
    }
}
