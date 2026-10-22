package io.github.marinosagap.aade.mydata.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Payment methods submission wrapper ({@code paymentMethodsDoc}).
 *
 * @param paymentMethods the invoice payments, or {@code null} when omitted
 */
public record PaymentMethodsDoc(List<InvoicePaymentMethod> paymentMethods) {

    public PaymentMethodsDoc {
        paymentMethods = paymentMethods == null ? null : List.copyOf(paymentMethods);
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
     * Mutable builder for {@link PaymentMethodsDoc}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it. A list that is never set remains {@code null}.</p>
     */
    public static final class Builder {

        private List<InvoicePaymentMethod> paymentMethods;

        private Builder() {
        }

        public Builder addPaymentMethod(InvoicePaymentMethod value) {
            Objects.requireNonNull(value, "value");
            if (paymentMethods == null) {
                paymentMethods = new ArrayList<>();
            }
            paymentMethods.add(value);
            return this;
        }

        public Builder paymentMethods(List<InvoicePaymentMethod> values) {
            this.paymentMethods = new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        /**
         * Builds an immutable {@link PaymentMethodsDoc}.
         *
         * @return the payment-methods document
         */
        public PaymentMethodsDoc build() {
            return new PaymentMethodsDoc(paymentMethods);
        }
    }
}
