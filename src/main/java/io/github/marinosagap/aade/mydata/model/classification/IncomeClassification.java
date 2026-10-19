package io.github.marinosagap.aade.mydata.model.classification;

import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationCategory;
import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationType;

import java.math.BigDecimal;

/**
 * One income classification row ({@code IncomeClassificationType}).
 *
 * @param classificationType     the AADE income classification type (E3_…)
 * @param classificationCategory the AADE income classification category
 * @param amount                 the classified amount
 * @param id                     optional row identifier
 */
public record IncomeClassification(
        IncomeClassificationType classificationType,
        IncomeClassificationCategory classificationCategory,
        BigDecimal amount,
        Integer id) {
}
