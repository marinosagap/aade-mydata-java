package io.github.marinosagap.aade.mydata.model.classification;

import io.github.marinosagap.aade.mydata.model.enums.ExpenseClassificationCategory;
import io.github.marinosagap.aade.mydata.model.enums.ExpenseClassificationType;
import io.github.marinosagap.aade.mydata.model.enums.VatCategory;
import io.github.marinosagap.aade.mydata.model.enums.VatExemptionCategory;

import java.math.BigDecimal;

/**
 * One expense classification row ({@code ExpenseClassificationType}).
 *
 * @param classificationType     the AADE expense classification type (E3_…/VAT_…)
 * @param classificationCategory the AADE expense classification category
 * @param amount                 the classified net amount
 * @param vatAmount              the corresponding VAT amount
 * @param vatCategory            the VAT rate category
 * @param vatExemptionCategory   the VAT exemption category
 * @param id                     optional row identifier
 */
public record ExpenseClassification(
        ExpenseClassificationType classificationType,
        ExpenseClassificationCategory classificationCategory,
        BigDecimal amount,
        BigDecimal vatAmount,
        VatCategory vatCategory,
        VatExemptionCategory vatExemptionCategory,
        Integer id) {
}
