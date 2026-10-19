package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.TransmissionFailure;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AadeBookInvoiceTest {

    @Test
    void componentNamesMatchXsdOrder() {
        assertArrayEquals(new String[]{
                "uid", "mark", "cancelledByMark", "authenticationCode", "transmissionFailure",
                "issuer", "counterpart", "invoiceHeader", "paymentMethods", "invoiceDetails",
                "taxesTotals", "invoiceSummary", "qrCodeUrl", "downloadingInvoiceUrl"},
                AddressTest.names(AadeBookInvoice.class));
    }

    @Test
    void componentTypesMatchXsd() {
        assertArrayEquals(new Class<?>[]{
                String.class, Long.class, Long.class, String.class, TransmissionFailure.class,
                Issuer.class, Counterpart.class, InvoiceHeader.class, PaymentMethods.class,
                List.class, TaxesTotals.class, InvoiceSummary.class, String.class, String.class},
                AddressTest.types(AadeBookInvoice.class));
    }

    @Test
    void defensivelyCopiesInvoiceDetails() {
        var rows = new ArrayList<InvoiceDetails>();
        var inv = new AadeBookInvoice(null, null, null, null, null, null, null,
                null, null, rows, null, null, null, null);
        rows.add(null);
        assertEquals(0, inv.invoiceDetails().size());
        assertThrows(UnsupportedOperationException.class, () -> inv.invoiceDetails().add(null));
    }

    @Test
    void keepsNullListAsNull() {
        var inv = new AadeBookInvoice(null, null, null, null, null, null, null,
                null, null, null, null, null, null, null);
        assertNull(inv.invoiceDetails());
        assertNull(inv.taxesTotals());
    }

    @Test
    void permitsAllNulls() {
        assertDoesNotThrow(() -> new AadeBookInvoice(
                null, null, null, null, null, null, null, null, null, null, null,
                null, null, null).hashCode());
    }
}
