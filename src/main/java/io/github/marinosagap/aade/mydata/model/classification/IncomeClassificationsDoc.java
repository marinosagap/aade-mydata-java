package io.github.marinosagap.aade.mydata.model.classification;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Request wrapper for income classifications ({@code incomeClassificationsDoc}).
 *
 * @param incomeInvoiceClassification the classifications, or {@code null} when omitted
 */
public record IncomeClassificationsDoc(List<InvoiceIncomeClassification> incomeInvoiceClassification) {

    public IncomeClassificationsDoc {
        incomeInvoiceClassification = incomeInvoiceClassification == null
                ? null : List.copyOf(incomeInvoiceClassification);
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
     * Mutable builder for {@link IncomeClassificationsDoc}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it. A list that is never set remains {@code null}.</p>
     */
    public static final class Builder {

        private List<InvoiceIncomeClassification> incomeInvoiceClassification;

        private Builder() {
        }

        public Builder addIncomeInvoiceClassification(InvoiceIncomeClassification value) {
            Objects.requireNonNull(value, "value");
            if (incomeInvoiceClassification == null) {
                incomeInvoiceClassification = new ArrayList<>();
            }
            incomeInvoiceClassification.add(value);
            return this;
        }

        public Builder incomeInvoiceClassification(List<InvoiceIncomeClassification> values) {
            this.incomeInvoiceClassification =
                    new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        /**
         * Builds an immutable {@link IncomeClassificationsDoc}.
         *
         * @return the income-classification document
         */
        public IncomeClassificationsDoc build() {
            return new IncomeClassificationsDoc(incomeInvoiceClassification);
        }
    }
}
