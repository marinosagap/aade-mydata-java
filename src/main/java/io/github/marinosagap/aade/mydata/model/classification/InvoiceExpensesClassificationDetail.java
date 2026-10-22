package io.github.marinosagap.aade.mydata.model.classification;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Expense classifications for one invoice line ({@code InvoicesExpensesClassificationDetailType}).
 *
 * @param lineNumber                      the invoice line number
 * @param expensesClassificationDetailData the classifications for the line
 */
public record InvoiceExpensesClassificationDetail(
        Integer lineNumber,
        List<ExpenseClassification> expensesClassificationDetailData) {

    public InvoiceExpensesClassificationDetail {
        expensesClassificationDetailData = expensesClassificationDetailData == null
                ? null : List.copyOf(expensesClassificationDetailData);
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
     * Mutable builder for {@link InvoiceExpensesClassificationDetail}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it. A list that is never set remains {@code null}.</p>
     */
    public static final class Builder {

        private Integer lineNumber;
        private List<ExpenseClassification> expensesClassificationDetailData;

        private Builder() {
        }

        public Builder lineNumber(Integer lineNumber) {
            this.lineNumber = lineNumber;
            return this;
        }

        public Builder addExpensesClassificationDetailData(ExpenseClassification value) {
            Objects.requireNonNull(value, "value");
            if (expensesClassificationDetailData == null) {
                expensesClassificationDetailData = new ArrayList<>();
            }
            expensesClassificationDetailData.add(value);
            return this;
        }

        public Builder expensesClassificationDetailData(List<ExpenseClassification> values) {
            this.expensesClassificationDetailData =
                    new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        /**
         * Builds an immutable {@link InvoiceExpensesClassificationDetail}.
         *
         * @return the invoice-line expense classifications
         */
        public InvoiceExpensesClassificationDetail build() {
            return new InvoiceExpensesClassificationDetail(lineNumber,
                    expensesClassificationDetailData);
        }
    }
}
