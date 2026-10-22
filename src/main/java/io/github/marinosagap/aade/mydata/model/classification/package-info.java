/**
 * Income and expense classification records.
 *
 * <p>Classification rows and their invoice/document roots expose a nested
 * {@code Builder} and a static {@code builder()} factory. Builders are mutable,
 * reusable and <strong>not thread-safe</strong>; {@code build()} returns a new
 * immutable record and does not reset the builder. They perform structural
 * checks only (rejecting {@code null} list setters and {@code null} elements),
 * not AADE business rules or schema-required-field checks. Call
 * {@link io.github.marinosagap.aade.mydata.xml.MydataXml#validate(Object)} when
 * an XSD check is needed.</p>
 *
 * <pre>{@code
 * IncomeClassification row = IncomeClassification.builder()
 *         .classificationType(IncomeClassificationType.E3_561_001)
 *         .classificationCategory(IncomeClassificationCategory.CATEGORY_1_1)
 *         .amount(new BigDecimal("100.00"))
 *         .build();
 * }</pre>
 *
 * <p>Builder methods use lower camel case; record accessors keep the exact AADE
 * or XSD component name.</p>
 */
package io.github.marinosagap.aade.mydata.model.classification;
