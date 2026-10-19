package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.testing.RecordComponents;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvoiceSupportRecordsTest {

    @Test
    void componentOrderMatchesXsd() {
        RecordComponents.assertNames(TaxesTotals.class, "taxes");
        RecordComponents.assertNames(TaxTotals.class, "taxType", "taxCategory", "underlyingValue", "taxAmount", "id");
        RecordComponents.assertNames(OtherDeliveryNoteHeader.class, "loadingAddress", "deliveryAddress", "startShippingBranch", "completeShippingBranch");
        RecordComponents.assertNames(Ship.class, "applicationId", "applicationDate", "doy", "shipId");
        RecordComponents.assertNames(CorrelatedEntity.class, "type", "entityData");
        RecordComponents.assertNames(ProvidersSignature.class, "SigningAuthor", "Signature", "EndToEndReferenceID");
        RecordComponents.assertNames(ECRToken.class, "SigningAuthor", "SessionNumber");
    }

    @Test
    void listComponentsAreDefensivelyCopiedAndNullPreserved() {
        var src = new java.util.ArrayList<>(List.of(new TaxTotals(null, null, null, BigDecimal.ONE, null)));
        var totals = new TaxesTotals(src);
        src.clear();
        assertEquals(1, totals.taxes().size());
        assertNull(new TaxesTotals(null).taxes());
        assertThrows(NullPointerException.class, () -> new TaxesTotals(java.util.Arrays.asList((TaxTotals) null)));
    }

    @Test
    void taxCategoryStoresRawCode() {
        var t = new TaxTotals(null, 18, null, BigDecimal.ONE, null);
        assertEquals(18, t.taxCategory());
    }

    @Test
    void equalityByValue() {
        assertEquals(new Ship("A", LocalDate.of(2026, 1, 2), "DOY", "S1"),
                new Ship("A", LocalDate.of(2026, 1, 2), "DOY", "S1"));
    }
}
