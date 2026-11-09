/**
 * Code lists defined by the AADE myDATA schema.
 *
 * <p>Each enum mirrors one XSD enumeration, for example
 * {@link io.github.marinosagap.aade.mydata.model.enums.InvoiceType},
 * {@link io.github.marinosagap.aade.mydata.model.enums.VatCategory},
 * {@link io.github.marinosagap.aade.mydata.model.enums.CountryCode} and
 * {@link io.github.marinosagap.aade.mydata.model.enums.CurrencyCode}.</p>
 *
 * <p>The original AADE value, which is what appears in the XML, is returned by
 * the {@code code()} accessor, and the static {@code fromCode} method looks a
 * constant up from it. Where the AADE value is not a valid Java identifier
 * (such as {@code "1.1"} for a sale invoice), the constant is named after its
 * meaning ({@code SALE_INVOICE}); the constant's documentation gives the Greek
 * description from the AADE schema. Code lists such as countries and currencies
 * use the code itself as the constant name.</p>
 */
package io.github.marinosagap.aade.mydata.model.enums;
