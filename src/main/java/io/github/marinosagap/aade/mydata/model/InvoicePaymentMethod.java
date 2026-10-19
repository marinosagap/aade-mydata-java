package io.github.marinosagap.aade.mydata.model;

import java.util.List;

/**
 * Payment methods for one invoice ({@code InvoicePaymentMethodType}).
 *
 * @param invoiceMark          the invoice mark
 * @param paymentMethodMark    the existing payment-method mark, when amending
 * @param entityVatNumber      the entity VAT number
 * @param paymentMethodDetails the payment entries
 */
public record InvoicePaymentMethod(
        Long invoiceMark,
        Long paymentMethodMark,
        String entityVatNumber,
        List<PaymentMethodDetail> paymentMethodDetails) {

    public InvoicePaymentMethod {
        paymentMethodDetails = paymentMethodDetails == null ? null : List.copyOf(paymentMethodDetails);
    }
}
