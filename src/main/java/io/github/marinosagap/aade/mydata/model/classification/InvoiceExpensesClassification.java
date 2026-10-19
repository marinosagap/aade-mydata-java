package io.github.marinosagap.aade.mydata.model.classification;

import io.github.marinosagap.aade.mydata.model.enums.TransactionMode;

import java.util.List;

/**
 * Expense classification of a single invoice ({@code InvoiceExpensesClassificationType}).
 *
 * <p>{@code transactionMode} and the detail list are a schema choice, but the
 * record accepts both; validity is enforced later, when the document is built.</p>
 *
 * @param invoiceMark                            the invoice mark
 * @param classificationMark                     the existing classification mark, when amending
 * @param entityVatNumber                        the entity VAT number
 * @param transactionMode                        recipient acceptance/rejection mode
 * @param invoicesExpensesClassificationDetails  per-line classifications
 * @param classificationPostMode                 optional posting mode
 */
public record InvoiceExpensesClassification(
        Long invoiceMark,
        Long classificationMark,
        String entityVatNumber,
        TransactionMode transactionMode,
        List<InvoiceExpensesClassificationDetail> invoicesExpensesClassificationDetails,
        Integer classificationPostMode) {

    public InvoiceExpensesClassification {
        invoicesExpensesClassificationDetails = invoicesExpensesClassificationDetails == null
                ? null : List.copyOf(invoicesExpensesClassificationDetails);
    }
}
