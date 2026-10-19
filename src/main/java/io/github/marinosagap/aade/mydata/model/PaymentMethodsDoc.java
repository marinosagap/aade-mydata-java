package io.github.marinosagap.aade.mydata.model;

import java.util.List;

/**
 * Payment methods submission wrapper ({@code paymentMethodsDoc}).
 *
 * @param paymentMethods the invoice payments, or {@code null} when omitted
 */
public record PaymentMethodsDoc(List<InvoicePaymentMethod> paymentMethods) {

    public PaymentMethodsDoc {
        paymentMethods = paymentMethods == null ? null : List.copyOf(paymentMethods);
    }
}
