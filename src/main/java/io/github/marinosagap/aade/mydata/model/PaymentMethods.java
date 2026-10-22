package io.github.marinosagap.aade.mydata.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link PaymentMethods}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it. A list that is never set remains {@code null}.</p>
     */
    public static final class Builder {

        private List<PaymentMethodDetail> paymentMethodDetails;

        private Builder() {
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
         * Builds an immutable {@link PaymentMethods}.
         *
         * @return the payment methods
         */
        public PaymentMethods build() {
            return new PaymentMethods(paymentMethodDetails);
        }
    }
}
