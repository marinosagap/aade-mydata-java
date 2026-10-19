package io.github.marinosagap.aade.mydata.model.classification;

import java.util.List;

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
}
