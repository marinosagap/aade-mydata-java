package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.PaymentMethodType;

import java.math.BigDecimal;

/**
 * One payment entry ({@code paymentMethodDetails} in the AADE XML schema).
 *
 * <p>{@code ProvidersSignature} and {@code ECRToken} keep the XSD
 * capitalisation because the component name is the XML element name.</p>
 *
 * @param type               payment method
 * @param amount             amount paid
 * @param paymentMethodInfo  free-text payment information
 * @param tipAmount          tip amount
 * @param transactionId      transaction identifier
 * @param tid                terminal (POS) identifier
 * @param ProvidersSignature provider signature block
 * @param ECRToken           ECR token block
 */
public record PaymentMethodDetail(
        PaymentMethodType type,
        BigDecimal amount,
        String paymentMethodInfo,
        BigDecimal tipAmount,
        String transactionId,
        String tid,
        ProvidersSignature ProvidersSignature,
        ECRToken ECRToken) {
}
