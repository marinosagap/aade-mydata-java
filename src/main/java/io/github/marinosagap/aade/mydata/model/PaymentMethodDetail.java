package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.PaymentMethodType;

import java.math.BigDecimal;

/**
 * One payment entry ({@code paymentMethodDetails} in the AADE XML schema).
 *
 * @param type              payment method
 * @param amount            amount paid
 * @param paymentMethodInfo free-text payment information
 * @param tipAmount         tip amount
 * @param transactionId     transaction identifier
 * @param tid               terminal (POS) identifier
 */
public record PaymentMethodDetail(
        PaymentMethodType type,
        BigDecimal amount,
        String paymentMethodInfo,
        BigDecimal tipAmount,
        String transactionId,
        String tid) {
}
