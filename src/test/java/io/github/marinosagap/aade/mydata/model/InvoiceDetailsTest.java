package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.VatCategory;
import io.github.marinosagap.aade.mydata.model.enums.VatExemptionCategory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class InvoiceDetailsTest {

    @Test
    void componentNamesMatchXsdOrder() {
        assertArrayEquals(new String[]{
                "lineNumber", "TaricNo", "itemCode", "itemDescr", "quantity", "netValue",
                "vatCategory", "vatAmount", "vatExemptionCategory", "discountOption",
                "withheldAmount", "stampDutyAmount", "feesAmount", "otherTaxesAmount",
                "deductionsAmount", "lineComments", "quantity15",
                "otherMeasurementUnitQuantity", "otherMeasurementUnitTitle",
                "notVAT195", "otherMovePurposeLineTitle"}, AddressTest.names(InvoiceDetails.class));
    }

    @Test
    void componentTypesMatchXsd() {
        assertArrayEquals(new Class<?>[]{
                Integer.class, String.class, String.class, String.class, BigDecimal.class,
                BigDecimal.class, VatCategory.class, BigDecimal.class, VatExemptionCategory.class,
                Boolean.class, BigDecimal.class, BigDecimal.class, BigDecimal.class,
                BigDecimal.class, BigDecimal.class, String.class, BigDecimal.class, Integer.class,
                String.class, Boolean.class, String.class},
                AddressTest.types(InvoiceDetails.class));
    }

    @Test
    void preservesTaricNoCapitalisation() {
        assertEquals("TaricNo", InvoiceDetails.class.getRecordComponents()[1].getName());
    }

    @Test
    void permitsAllNulls() {
        assertDoesNotThrow(() -> new InvoiceDetails(
                null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null).hashCode());
    }
}
