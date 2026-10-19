package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.CurrencyCode;
import io.github.marinosagap.aade.mydata.model.enums.InvoiceType;
import io.github.marinosagap.aade.mydata.model.enums.InvoiceVariationType;
import io.github.marinosagap.aade.mydata.model.enums.MovePurpose;
import io.github.marinosagap.aade.mydata.model.enums.ReceivingNotePurpose;
import io.github.marinosagap.aade.mydata.model.enums.ReverseDeliveryNotePurpose;
import io.github.marinosagap.aade.mydata.model.enums.SpecialInvoiceCategory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvoiceHeaderTest {

    @Test
    void componentNamesMatchXsdOrder() {
        assertArrayEquals(new String[]{
                "series", "aa", "issueDate", "invoiceType", "vatPaymentSuspension", "currency",
                "exchangeRate", "correlatedInvoices", "selfPricing", "dispatchDate", "dispatchTime",
                "vehicleNumber", "movePurpose", "fuelInvoice", "specialInvoiceCategory",
                "invoiceVariationType", "otherCorrelatedEntities", "otherDeliveryNoteHeader",
                "isDeliveryNote", "otherMovePurposeTitle", "thirdPartyCollection",
                "multipleConnectedMarks", "tableAA", "totalCancelDeliveryOrders",
                "reverseDeliveryNote", "reverseDeliveryNotePurpose", "toWeigh",
                "receivingNotePurpose", "otherReceivingNotePurposeTitle", "nonObligatedRecipient",
                "withoutDigitalTransportTracking"}, AddressTest.names(InvoiceHeader.class));
    }

    @Test
    void componentTypesMatchXsd() {
        assertArrayEquals(new Class<?>[]{
                String.class, String.class, LocalDate.class, InvoiceType.class, Boolean.class,
                CurrencyCode.class, BigDecimal.class, List.class, Boolean.class, LocalDate.class,
                LocalTime.class, String.class, MovePurpose.class, Boolean.class,
                SpecialInvoiceCategory.class, InvoiceVariationType.class, List.class,
                OtherDeliveryNoteHeader.class, Boolean.class, String.class, Boolean.class, List.class,
                String.class, Boolean.class, Boolean.class, ReverseDeliveryNotePurpose.class,
                Boolean.class, ReceivingNotePurpose.class, String.class, Boolean.class, Boolean.class},
                AddressTest.types(InvoiceHeader.class));
    }

    @Test
    void defensivelyCopiesLists() {
        var correlated = new ArrayList<Long>();
        correlated.add(10L);
        var marks = new ArrayList<Long>();
        marks.add(1L);
        var others = new ArrayList<CorrelatedEntity>();
        others.add(new CorrelatedEntity(null, null));
        var h = new InvoiceHeader("A", "1", LocalDate.of(2026, 10, 19), InvoiceType.SALE_INVOICE,
                null, CurrencyCode.EUR, new BigDecimal("1.00"), correlated, null, null, null,
                null, null, null, null, null, others, null, null, null, null, marks, null,
                null, null, null, null, null, null, null, null);
        correlated.add(11L);
        marks.add(2L);
        others.clear();
        assertEquals(List.of(10L), h.correlatedInvoices());
        assertEquals(List.of(1L), h.multipleConnectedMarks());
        assertEquals(1, h.otherCorrelatedEntities().size());
        assertThrows(UnsupportedOperationException.class, () -> h.correlatedInvoices().add(12L));
        assertThrows(UnsupportedOperationException.class, () -> h.multipleConnectedMarks().add(3L));
        assertThrows(UnsupportedOperationException.class, () -> h.otherCorrelatedEntities().clear());
    }

    @Test
    void permitsAllNulls() {
        var h = new InvoiceHeader(
                null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null);
        assertDoesNotThrow(h::hashCode);
        assertNull(h.correlatedInvoices());
        assertNull(h.multipleConnectedMarks());
        assertNull(h.otherCorrelatedEntities());
    }
}
