package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.TaxType;

import java.math.BigDecimal;

/**
 * One tax total row ({@code TaxTotalsType} in the AADE schema).
 *
 * <p>{@code taxCategory} is intentionally untyped: its meaning depends on
 * {@code taxType} and it is one of four different category tables. Range
 * validation belongs to the transport phase.</p>
 *
 * @param taxType         the tax family
 * @param taxCategory     the raw AADE category code, interpreted via {@code taxType}
 * @param underlyingValue the value the tax is computed on
 * @param taxAmount       the tax amount
 * @param id              optional row identifier
 */
public record TaxTotals(
        TaxType taxType,
        Integer taxCategory,
        BigDecimal underlyingValue,
        BigDecimal taxAmount,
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
     * Mutable builder for {@link TaxTotals}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it.</p>
     */
    public static final class Builder {

        private TaxType taxType;
        private Integer taxCategory;
        private BigDecimal underlyingValue;
        private BigDecimal taxAmount;
        private Integer id;

        private Builder() {
        }

        public Builder taxType(TaxType taxType) {
            this.taxType = taxType;
            return this;
        }

        public Builder taxCategory(Integer taxCategory) {
            this.taxCategory = taxCategory;
            return this;
        }

        public Builder underlyingValue(BigDecimal underlyingValue) {
            this.underlyingValue = underlyingValue;
            return this;
        }

        public Builder taxAmount(BigDecimal taxAmount) {
            this.taxAmount = taxAmount;
            return this;
        }

        public Builder id(Integer id) {
            this.id = id;
            return this;
        }

        /**
         * Builds an immutable {@link TaxTotals}.
         *
         * @return the tax total
         */
        public TaxTotals build() {
            return new TaxTotals(taxType, taxCategory, underlyingValue, taxAmount, id);
        }
    }
}
