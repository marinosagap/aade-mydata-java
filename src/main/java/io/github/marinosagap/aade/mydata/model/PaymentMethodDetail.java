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

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link PaymentMethodDetail}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it.</p>
     */
    public static final class Builder {

        private PaymentMethodType type;
        private BigDecimal amount;
        private String paymentMethodInfo;
        private BigDecimal tipAmount;
        private String transactionId;
        private String tid;
        private ProvidersSignature ProvidersSignature;
        private ECRToken ECRToken;

        private Builder() {
        }

        public Builder type(PaymentMethodType type) {
            this.type = type;
            return this;
        }

        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public Builder paymentMethodInfo(String paymentMethodInfo) {
            this.paymentMethodInfo = paymentMethodInfo;
            return this;
        }

        public Builder tipAmount(BigDecimal tipAmount) {
            this.tipAmount = tipAmount;
            return this;
        }

        public Builder transactionId(String transactionId) {
            this.transactionId = transactionId;
            return this;
        }

        public Builder tid(String tid) {
            this.tid = tid;
            return this;
        }

        public Builder providersSignature(ProvidersSignature providersSignature) {
            this.ProvidersSignature = providersSignature;
            return this;
        }

        public Builder ecrToken(ECRToken ecrToken) {
            this.ECRToken = ecrToken;
            return this;
        }

        /**
         * Builds an immutable {@link PaymentMethodDetail}.
         *
         * @return the payment method detail
         */
        public PaymentMethodDetail build() {
            return new PaymentMethodDetail(type, amount, paymentMethodInfo,
                    tipAmount, transactionId, tid, ProvidersSignature, ECRToken);
        }
    }
}
