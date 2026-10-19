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
}
