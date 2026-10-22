package io.github.marinosagap.aade.mydata.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link InvoicePaymentMethod}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it. A list that is never set remains {@code null}.</p>
     */
    public static final class Builder {

        private Long invoiceMark;
        private Long paymentMethodMark;
        private String entityVatNumber;
        private List<PaymentMethodDetail> paymentMethodDetails;

        private Builder() {
        }

        public Builder invoiceMark(Long invoiceMark) {
            this.invoiceMark = invoiceMark;
            return this;
        }

        public Builder paymentMethodMark(Long paymentMethodMark) {
            this.paymentMethodMark = paymentMethodMark;
            return this;
        }

        public Builder entityVatNumber(String entityVatNumber) {
            this.entityVatNumber = entityVatNumber;
            return this;
        }

        public Builder addPaymentMethodDetail(PaymentMethodDetail value) {
            Objects.requireNonNull(value, "value");
            if (paymentMethodDetails == null) {
                paymentMethodDetails = new ArrayList<>();
            }
            paymentMethodDetails.add(value);
            return this;
        }

        public Builder paymentMethodDetails(List<PaymentMethodDetail> values) {
            this.paymentMethodDetails =
                    new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        /**
         * Builds an immutable {@link InvoicePaymentMethod}.
         *
         * @return the invoice payment method
         */
        public InvoicePaymentMethod build() {
            return new InvoicePaymentMethod(invoiceMark, paymentMethodMark,
                    entityVatNumber, paymentMethodDetails);
        }
    }
}
