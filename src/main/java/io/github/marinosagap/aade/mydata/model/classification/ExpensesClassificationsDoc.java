package io.github.marinosagap.aade.mydata.model.classification;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Request wrapper for expense classifications ({@code expensesClassificationsDoc}).
 *
 * @param expensesInvoiceClassification the classifications, or {@code null} when omitted
 */
public record ExpensesClassificationsDoc(List<InvoiceExpensesClassification> expensesInvoiceClassification) {

    public ExpensesClassificationsDoc {
        expensesInvoiceClassification = expensesInvoiceClassification == null
                ? null : List.copyOf(expensesInvoiceClassification);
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
     * Mutable builder for {@link ExpensesClassificationsDoc}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it. A list that is never set remains {@code null}.</p>
     */
    public static final class Builder {

        private List<InvoiceExpensesClassification> expensesInvoiceClassification;

        private Builder() {
        }

        public Builder addExpensesInvoiceClassification(InvoiceExpensesClassification value) {
            Objects.requireNonNull(value, "value");
            if (expensesInvoiceClassification == null) {
                expensesInvoiceClassification = new ArrayList<>();
            }
            expensesInvoiceClassification.add(value);
            return this;
        }

        public Builder expensesInvoiceClassification(
                List<InvoiceExpensesClassification> values) {
            this.expensesInvoiceClassification =
                    new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        /**
         * Builds an immutable {@link ExpensesClassificationsDoc}.
         *
         * @return the expense-classification document
         */
        public ExpensesClassificationsDoc build() {
            return new ExpensesClassificationsDoc(expensesInvoiceClassification);
        }
    }
}
