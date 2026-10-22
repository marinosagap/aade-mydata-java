/**
 * Immutable AADE myDATA model records.
 *
 * <p>Submission records in this package expose a nested {@code Builder} and a
 * static {@code builder()} factory. Builders are mutable, reusable and
 * <strong>not thread-safe</strong>; {@code build()} returns a new immutable
 * record and does not reset the builder. They perform structural checks only
 * (rejecting {@code null} list setters and {@code null} elements), not AADE
 * business rules or schema-required-field checks. Call
 * {@link io.github.marinosagap.aade.mydata.xml.MydataXml#validate(Object)} when
 * an XSD check is needed.</p>
 *
 * <pre>{@code
 * InvoiceHeader header = InvoiceHeader.builder()
 *         .series("A")
 *         .aa("1")
 *         .issueDate(LocalDate.of(2026, 10, 22))
 *         .invoiceType(InvoiceType.SALE_INVOICE)
 *         .build();
 * }</pre>
 *
 * <p>Builder methods use lower camel case. Record accessors keep the exact AADE
 * or XSD component name, including unconventional capitalisation such as
 * {@code TaricNo}, {@code notVAT195}, {@code tableAA},
 * {@code ProvidersSignature} and {@code ECRToken}.</p>
 */
package io.github.marinosagap.aade.mydata.model;
