package io.github.marinosagap.aade.mydata.model.classification;

import io.github.marinosagap.aade.mydata.model.enums.TransactionMode;

import java.util.List;

/**
 * Income classification of a single invoice ({@code InvoiceIncomeClassificationType}).
 *
 * <p>{@code transactionMode} and the detail list are a schema choice, but the
 * record accepts both; validity is enforced later, when the document is built.</p>
 *
 * @param invoiceMark                          the invoice mark
 * @param classificationMark                   the existing classification mark, when amending
 * @param entityVatNumber                      the entity VAT number
 * @param transactionMode                      recipient acceptance/rejection mode
 * @param invoicesIncomeClassificationDetails  per-line classifications
 */
public record InvoiceIncomeClassification(
        Long invoiceMark,
        Long classificationMark,
        String entityVatNumber,
        TransactionMode transactionMode,
        List<InvoiceIncomeClassificationDetail> invoicesIncomeClassificationDetails) {

    public InvoiceIncomeClassification {
        invoicesIncomeClassificationDetails = invoicesIncomeClassificationDetails == null
                ? null : List.copyOf(invoicesIncomeClassificationDetails);
    }
}
