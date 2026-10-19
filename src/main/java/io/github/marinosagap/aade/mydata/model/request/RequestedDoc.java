package io.github.marinosagap.aade.mydata.model.request;

import io.github.marinosagap.aade.mydata.model.CancelledInvoicesDoc;
import io.github.marinosagap.aade.mydata.model.InvoicesDoc;
import io.github.marinosagap.aade.mydata.model.PaymentMethodsDoc;
import io.github.marinosagap.aade.mydata.model.classification.ExpensesClassificationsDoc;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassificationsDoc;

/**
 * Book documents returned by a requested-document call ({@code RequestedDoc}).
 *
 * @param continuationToken         paging cursor, or {@code null} on the last page
 * @param invoicesDoc               invoices
 * @param cancelledInvoicesDoc      cancellations
 * @param incomeClassificationsDoc  income classifications
 * @param expensesClassificationsDoc expense classifications
 * @param paymentMethodsDoc         payment methods
 */
public record RequestedDoc(
        ContinuationToken continuationToken,
        InvoicesDoc invoicesDoc,
        CancelledInvoicesDoc cancelledInvoicesDoc,
        IncomeClassificationsDoc incomeClassificationsDoc,
        ExpensesClassificationsDoc expensesClassificationsDoc,
        PaymentMethodsDoc paymentMethodsDoc) {
}
