package io.github.marinosagap.aade.mydata.model.classification;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Income classifications for one invoice line ({@code InvoicesIncomeClassificationDetailType}).
 *
 * @param lineNumber                    the invoice line number
 * @param incomeClassificationDetailData the classifications for the line
 */
public record InvoiceIncomeClassificationDetail(
        Integer lineNumber,
        List<IncomeClassification> incomeClassificationDetailData) {

    public InvoiceIncomeClassificationDetail {
        incomeClassificationDetailData = incomeClassificationDetailData == null
                ? null : List.copyOf(incomeClassificationDetailData);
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
     * Mutable builder for {@link InvoiceIncomeClassificationDetail}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it. A list that is never set remains {@code null}.</p>
     */
    public static final class Builder {

        private Integer lineNumber;
        private List<IncomeClassification> incomeClassificationDetailData;

        private Builder() {
        }

        public Builder lineNumber(Integer lineNumber) {
            this.lineNumber = lineNumber;
            return this;
        }

        public Builder addIncomeClassificationDetailData(IncomeClassification value) {
            Objects.requireNonNull(value, "value");
            if (incomeClassificationDetailData == null) {
                incomeClassificationDetailData = new ArrayList<>();
            }
            incomeClassificationDetailData.add(value);
            return this;
        }

        public Builder incomeClassificationDetailData(List<IncomeClassification> values) {
            this.incomeClassificationDetailData =
                    new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        /**
         * Builds an immutable {@link InvoiceIncomeClassificationDetail}.
         *
         * @return the invoice-line income classifications
         */
        public InvoiceIncomeClassificationDetail build() {
            return new InvoiceIncomeClassificationDetail(lineNumber,
                    incomeClassificationDetailData);
        }
    }
}
