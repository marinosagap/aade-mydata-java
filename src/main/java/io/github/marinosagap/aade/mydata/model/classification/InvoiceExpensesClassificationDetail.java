package io.github.marinosagap.aade.mydata.model.classification;

import java.util.List;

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
}
