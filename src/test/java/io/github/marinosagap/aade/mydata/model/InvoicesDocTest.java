package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.CountryCode;
import io.github.marinosagap.aade.mydata.model.enums.CurrencyCode;
import io.github.marinosagap.aade.mydata.model.enums.InvoiceType;
import io.github.marinosagap.aade.mydata.model.enums.PaymentMethodType;
import io.github.marinosagap.aade.mydata.model.enums.VatCategory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvoicesDocTest {

    @Test
    void rootComponentIsSingularInvoice() {
        assertArrayEquals(new String[]{"invoice"}, AddressTest.names(InvoicesDoc.class));
        assertArrayEquals(new Class<?>[]{List.class}, AddressTest.types(InvoicesDoc.class));
    }

    @Test
    void buildsAndComparesAFullGraph() {
        var first = sampleInvoice();
        var second = sampleInvoice();

        var doc = new InvoicesDoc(List.of(first));
        var other = new InvoicesDoc(List.of(second));

        assertNotSame(first, second);
        assertEquals(doc, other);
        assertEquals(first, second);
        assertEquals(first.issuer(), second.issuer());
        assertEquals(first.counterpart(), second.counterpart());
        assertEquals(first.invoiceHeader(), second.invoiceHeader());
        assertEquals(first.paymentMethods(), second.paymentMethods());
        assertEquals(first.invoiceDetails(), second.invoiceDetails());
        assertEquals(first.invoiceSummary(), second.invoiceSummary());

        assertEquals("123456789", first.issuer().vatNumber());
        assertEquals("987654321", first.counterpart().vatNumber());
        assertEquals("Widget", first.invoiceDetails().getFirst().itemDescr());
        assertEquals(new BigDecimal("124.00"), first.invoiceSummary().totalGrossValue());
    }

    @Test
    void defensivelyCopiesRootList() {
        var list = new ArrayList<AadeBookInvoice>();
        var doc = new InvoicesDoc(list);
        list.add(null);
        assertEquals(0, doc.invoice().size());
        assertThrows(UnsupportedOperationException.class, () -> doc.invoice().add(null));
    }

    @Test
    void keepsNullListAsNull() {
        assertNull(new InvoicesDoc(null).invoice());
    }

    private static AadeBookInvoice sampleInvoice() {
        var address = new Address("Ermou", "1", "10563", "Athens");
        var issuer = new Issuer("123456789", CountryCode.GR, 0, "Seller", address,
                null, null, null);
        var counterpart = new Counterpart("987654321", CountryCode.GR, 0, "Buyer",
                address, null, null, null);
        var header = new InvoiceHeader(
                "A",                          // series
                "1",                          // aa
                LocalDate.of(2026, 10, 19),   // issueDate
                InvoiceType.SALE_INVOICE,     // invoiceType
                false,                        // vatPaymentSuspension
                CurrencyCode.EUR,             // currency
                null,                         // exchangeRate
                List.of(),                    // correlatedInvoices
                null,                         // selfPricing
                null,                         // dispatchDate
                null,                         // dispatchTime
                null,                         // vehicleNumber
                null,                         // movePurpose
                null,                         // fuelInvoice
                null,                         // specialInvoiceCategory
                null,                         // invoiceVariationType
                null,                         // otherCorrelatedEntities
                null,                         // otherDeliveryNoteHeader
                false,                        // isDeliveryNote
                null,                         // otherMovePurposeTitle
                null,                         // thirdPartyCollection
                null,                         // multipleConnectedMarks
                null,                         // tableAA
                null,                         // totalCancelDeliveryOrders
                null,                         // reverseDeliveryNote
                null,                         // reverseDeliveryNotePurpose
                null,                         // toWeigh
                null,                         // receivingNotePurpose
                null,                         // otherReceivingNotePurposeTitle
                null,                         // nonObligatedRecipient
                null);                        // withoutDigitalTransportTracking
        var row = new InvoiceDetails(1, null, null, null, "Widget", null,
                new BigDecimal("1"), null, null, new BigDecimal("100.00"),
                VatCategory.STANDARD_24, new BigDecimal("24.00"),
                null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null);
        var summary = new InvoiceSummary(new BigDecimal("100.00"),
                new BigDecimal("24.00"), null, null, null, null, null,
                new BigDecimal("124.00"), null, null);
        return new AadeBookInvoice(null, null, null, null, null, issuer,
                counterpart, header, new PaymentMethods(List.of(
                        new PaymentMethodDetail(PaymentMethodType.CASH,
                                new BigDecimal("124.00"), null, null, null, null, null, null))),
                List.of(row), null, summary, null, null);
    }
}
