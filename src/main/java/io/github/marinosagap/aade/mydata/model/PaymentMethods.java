package io.github.marinosagap.aade.mydata.model;

import java.util.List;

/**
 * The payment methods of an invoice ({@code paymentMethods} in the AADE XML
 * schema).
 *
 * @param paymentMethodDetails the individual payment entries
 */
public record PaymentMethods(List<PaymentMethodDetail> paymentMethodDetails) {

    public PaymentMethods {
        paymentMethodDetails = paymentMethodDetails == null ? null : List.copyOf(paymentMethodDetails);
    }
}
