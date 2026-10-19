package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.classification.IncomeClassification;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvoiceSummaryTest {

    @Test
    void componentNamesMatchXsdOrder() {
        assertArrayEquals(new String[]{
                "totalNetValue", "totalVatAmount", "totalWithheldAmount", "totalFeesAmount",
                "totalStampDutyAmount", "totalOtherTaxesAmount", "totalDeductionsAmount",
                "totalGrossValue", "incomeClassification", "expensesClassification"},
                AddressTest.names(InvoiceSummary.class));
    }

    @Test
    void componentTypesMatchXsd() {
        assertArrayEquals(new Class<?>[]{
                BigDecimal.class, BigDecimal.class, BigDecimal.class, BigDecimal.class,
                BigDecimal.class, BigDecimal.class, BigDecimal.class, BigDecimal.class,
                List.class, List.class},
                AddressTest.types(InvoiceSummary.class));
    }

    @Test
    void preservesBigDecimalScale() {
        var a = new InvoiceSummary(new BigDecimal("1.0"), null, null, null, null, null, null, null, null, null);
        var b = new InvoiceSummary(new BigDecimal("1.00"), null, null, null, null, null, null, null, null, null);
        assertEquals(0, a.totalNetValue().compareTo(b.totalNetValue()));
        assertNotEquals(a, b); // records use BigDecimal.equals, which is scale-sensitive
    }

    @Test
    void classificationListsAreGuarded() {
        var income = new ArrayList<IncomeClassification>();
        var summary = new InvoiceSummary(null, null, null, null, null, null, null, null,
                income, null);
        income.add(null);
        assertEquals(0, summary.incomeClassification().size());
        assertThrows(UnsupportedOperationException.class,
                () -> summary.incomeClassification().clear());
        assertNull(summary.expensesClassification());
    }
}
