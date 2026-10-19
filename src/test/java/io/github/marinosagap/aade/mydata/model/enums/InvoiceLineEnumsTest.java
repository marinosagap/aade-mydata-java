package io.github.marinosagap.aade.mydata.model.enums;

import io.github.marinosagap.aade.mydata.testing.EnumAssertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvoiceLineEnumsTest {

    @Test
    void movePurposeCodes() {
        EnumAssertions.assertCodes(MovePurpose.class, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
                11, 12, 13, 14, 15, 16, 17, 18, 19, 20);
        assertEquals(MovePurpose.SALE, MovePurpose.fromCode(1));
    }

    @Test
    void recTypeCodes() {
        EnumAssertions.assertCodes(RecType.class, 1, 2, 3, 4, 5, 6, 7);
    }

    @Test
    void invoiceDetailTypeCodes() {
        EnumAssertions.assertCodes(InvoiceDetailType.class, 1, 2);
    }

    @Test
    void invoiceVariationTypeCodes() {
        EnumAssertions.assertCodes(InvoiceVariationType.class, 1, 2, 3, 4);
    }

    @Test
    void specialInvoiceCategoryCodes() {
        EnumAssertions.assertCodes(SpecialInvoiceCategory.class, 1, 2, 3, 4, 5, 6, 7,
                8, 9, 10, 11, 12, 13);
    }

    @Test
    void reverseDeliveryNotePurposeCodes() {
        EnumAssertions.assertCodes(ReverseDeliveryNotePurpose.class, 1, 2, 3, 4, 5);
    }

    @Test
    void receivingNotePurposeCodes() {
        EnumAssertions.assertCodes(ReceivingNotePurpose.class, 1, 2, 3, 4, 5, 6, 7);
    }

    @Test
    void unitMeasurementCodes() {
        EnumAssertions.assertCodes(UnitMeasurement.class, 1, 2, 3, 4, 5, 6, 7);
    }

    @Test
    void unknownCodeThrows() {
        assertThrows(IllegalArgumentException.class, () -> MovePurpose.fromCode(21));
        assertThrows(IllegalArgumentException.class, () -> UnitMeasurement.fromCode(0));
    }
}
