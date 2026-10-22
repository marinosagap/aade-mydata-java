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

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link ExpenseClassification}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it.</p>
     */
    public static final class Builder {

        private ExpenseClassificationType classificationType;
        private ExpenseClassificationCategory classificationCategory;
        private BigDecimal amount;
        private BigDecimal vatAmount;
        private VatCategory vatCategory;
        private VatExemptionCategory vatExemptionCategory;
        private Integer id;

        private Builder() {
        }

        public Builder classificationType(ExpenseClassificationType classificationType) {
            this.classificationType = classificationType;
            return this;
        }

        public Builder classificationCategory(ExpenseClassificationCategory classificationCategory) {
            this.classificationCategory = classificationCategory;
            return this;
        }

        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public Builder vatAmount(BigDecimal vatAmount) {
            this.vatAmount = vatAmount;
            return this;
        }

        public Builder vatCategory(VatCategory vatCategory) {
            this.vatCategory = vatCategory;
            return this;
        }

        public Builder vatExemptionCategory(VatExemptionCategory vatExemptionCategory) {
            this.vatExemptionCategory = vatExemptionCategory;
            return this;
        }

        public Builder id(Integer id) {
            this.id = id;
            return this;
        }

        /**
         * Builds an immutable {@link ExpenseClassification}.
         *
         * @return the expense classification
         */
        public ExpenseClassification build() {
            return new ExpenseClassification(classificationType,
                    classificationCategory, amount, vatAmount, vatCategory,
                    vatExemptionCategory, id);
        }
    }
}
