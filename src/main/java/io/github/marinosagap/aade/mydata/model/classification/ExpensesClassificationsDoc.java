package io.github.marinosagap.aade.mydata.model.classification;

import java.util.List;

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
}
