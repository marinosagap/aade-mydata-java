package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.testing.RecordComponents;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentAndCancellationRecordsTest {

    @Test
    void componentOrderMatchesXsd() {
        RecordComponents.assertNames(PaymentMethodsDoc.class, "paymentMethods");
        RecordComponents.assertNames(InvoicePaymentMethod.class,
                "invoiceMark", "paymentMethodMark", "entityVatNumber", "paymentMethodDetails");
        RecordComponents.assertNames(CancelledInvoicesDoc.class, "cancelledInvoice");
        RecordComponents.assertNames(CancelledInvoice.class,
                "invoiceMark", "cancellationMark", "cancellationDate");
    }

    @Test
    void listsAreGuarded() {
        assertNull(new PaymentMethodsDoc(null).paymentMethods());
        assertNull(new CancelledInvoicesDoc(null).cancelledInvoice());
        assertNull(new InvoicePaymentMethod(null, null, null, null).paymentMethodDetails());
        assertThrows(NullPointerException.class,
                () -> new PaymentMethodsDoc(Arrays.asList((InvoicePaymentMethod) null)));
        assertThrows(NullPointerException.class,
                () -> new CancelledInvoicesDoc(Arrays.asList((CancelledInvoice) null)));

        var details = new ArrayList<>(List.of(
                new PaymentMethodDetail(null, null, null, null, null, null, null, null)));
        var doc = new PaymentMethodsDoc(new ArrayList<>(List.of(
                new InvoicePaymentMethod(1L, null, null, details))));
        details.clear();
        assertEquals(1, doc.paymentMethods().getFirst().paymentMethodDetails().size());
        assertThrows(UnsupportedOperationException.class, () -> doc.paymentMethods().clear());
    }

    @Test
    void cancellationKeepsDate() {
        var c = new CancelledInvoice(1L, 2L, LocalDate.of(2026, 10, 19));
        assertEquals(LocalDate.of(2026, 10, 19), c.cancellationDate());
    }
}
