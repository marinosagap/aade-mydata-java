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

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link IncomeClassification}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it.</p>
     */
    public static final class Builder {

        private IncomeClassificationType classificationType;
        private IncomeClassificationCategory classificationCategory;
        private BigDecimal amount;
        private Integer id;

        private Builder() {
        }

        public Builder classificationType(IncomeClassificationType classificationType) {
            this.classificationType = classificationType;
            return this;
        }

        public Builder classificationCategory(IncomeClassificationCategory classificationCategory) {
            this.classificationCategory = classificationCategory;
            return this;
        }

        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public Builder id(Integer id) {
            this.id = id;
            return this;
        }

        /**
         * Builds an immutable {@link IncomeClassification}.
         *
         * @return the income classification
         */
        public IncomeClassification build() {
            return new IncomeClassification(classificationType,
                    classificationCategory, amount, id);
        }
    }
}
