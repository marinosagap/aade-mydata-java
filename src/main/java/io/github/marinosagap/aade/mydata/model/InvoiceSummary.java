package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.classification.ExpenseClassification;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassification;

import java.math.BigDecimal;
import java.util.List;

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
}
