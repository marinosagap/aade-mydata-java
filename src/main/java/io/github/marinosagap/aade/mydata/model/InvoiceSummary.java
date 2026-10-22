package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.classification.ExpenseClassification;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Invoice totals ({@code invoiceSummary} in the AADE XML schema).
 *
 * <p>Amounts are kept exactly as supplied: scale is not normalised, so
 * {@code 1.0} and {@code 1.00} are different record values even though they
 * compare equal with {@link BigDecimal#compareTo(BigDecimal)}.</p>
 *
 * @param totalNetValue          total net value
 * @param totalVatAmount         total VAT amount
 * @param totalWithheldAmount    total withheld amount
 * @param totalFeesAmount        total fees amount
 * @param totalStampDutyAmount   total stamp duty amount
 * @param totalOtherTaxesAmount  total other taxes amount
 * @param totalDeductionsAmount  total deductions amount
 * @param totalGrossValue        total gross value
 * @param incomeClassification   income classifications for the invoice
 * @param expensesClassification expense classifications for the invoice
 */
public record InvoiceSummary(
        BigDecimal totalNetValue,
        BigDecimal totalVatAmount,
        BigDecimal totalWithheldAmount,
        BigDecimal totalFeesAmount,
        BigDecimal totalStampDutyAmount,
        BigDecimal totalOtherTaxesAmount,
        BigDecimal totalDeductionsAmount,
        BigDecimal totalGrossValue,
        List<IncomeClassification> incomeClassification,
        List<ExpenseClassification> expensesClassification) {

    public InvoiceSummary {
        incomeClassification = incomeClassification == null ? null : List.copyOf(incomeClassification);
        expensesClassification = expensesClassification == null ? null : List.copyOf(expensesClassification);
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
     * Mutable builder for {@link InvoiceSummary}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it. Lists that are never set remain {@code null}.</p>
     */
    public static final class Builder {

        private BigDecimal totalNetValue;
        private BigDecimal totalVatAmount;
        private BigDecimal totalWithheldAmount;
        private BigDecimal totalFeesAmount;
        private BigDecimal totalStampDutyAmount;
        private BigDecimal totalOtherTaxesAmount;
        private BigDecimal totalDeductionsAmount;
        private BigDecimal totalGrossValue;
        private List<IncomeClassification> incomeClassification;
        private List<ExpenseClassification> expensesClassification;

        private Builder() {
        }

        public Builder totalNetValue(BigDecimal totalNetValue) {
            this.totalNetValue = totalNetValue;
            return this;
        }

        public Builder totalVatAmount(BigDecimal totalVatAmount) {
            this.totalVatAmount = totalVatAmount;
            return this;
        }

        public Builder totalWithheldAmount(BigDecimal totalWithheldAmount) {
            this.totalWithheldAmount = totalWithheldAmount;
            return this;
        }

        public Builder totalFeesAmount(BigDecimal totalFeesAmount) {
            this.totalFeesAmount = totalFeesAmount;
            return this;
        }

        public Builder totalStampDutyAmount(BigDecimal totalStampDutyAmount) {
            this.totalStampDutyAmount = totalStampDutyAmount;
            return this;
        }

        public Builder totalOtherTaxesAmount(BigDecimal totalOtherTaxesAmount) {
            this.totalOtherTaxesAmount = totalOtherTaxesAmount;
            return this;
        }

        public Builder totalDeductionsAmount(BigDecimal totalDeductionsAmount) {
            this.totalDeductionsAmount = totalDeductionsAmount;
            return this;
        }

        public Builder totalGrossValue(BigDecimal totalGrossValue) {
            this.totalGrossValue = totalGrossValue;
            return this;
        }

        public Builder addIncomeClassification(IncomeClassification value) {
            Objects.requireNonNull(value, "value");
            if (incomeClassification == null) {
                incomeClassification = new ArrayList<>();
            }
            incomeClassification.add(value);
            return this;
        }

        public Builder incomeClassification(List<IncomeClassification> values) {
            this.incomeClassification =
                    new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        public Builder addExpenseClassification(ExpenseClassification value) {
            Objects.requireNonNull(value, "value");
            if (expensesClassification == null) {
                expensesClassification = new ArrayList<>();
            }
            expensesClassification.add(value);
            return this;
        }

        public Builder expensesClassification(List<ExpenseClassification> values) {
            this.expensesClassification =
                    new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        /**
         * Builds an immutable {@link InvoiceSummary}.
         *
         * @return the invoice summary
         */
        public InvoiceSummary build() {
            return new InvoiceSummary(totalNetValue, totalVatAmount,
                    totalWithheldAmount, totalFeesAmount, totalStampDutyAmount,
                    totalOtherTaxesAmount, totalDeductionsAmount, totalGrossValue,
                    incomeClassification, expensesClassification);
        }
    }
}
