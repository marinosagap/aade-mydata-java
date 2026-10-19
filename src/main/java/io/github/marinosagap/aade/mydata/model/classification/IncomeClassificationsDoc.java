package io.github.marinosagap.aade.mydata.model.classification;

import java.util.List;

/**
 * Request wrapper for income classifications ({@code incomeClassificationsDoc}).
 *
 * @param incomeInvoiceClassification the classifications, or {@code null} when omitted
 */
public record IncomeClassificationsDoc(List<InvoiceIncomeClassification> incomeInvoiceClassification) {

    public IncomeClassificationsDoc {
        incomeInvoiceClassification = incomeInvoiceClassification == null
                ? null : List.copyOf(incomeInvoiceClassification);
    }
}
