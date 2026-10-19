package io.github.marinosagap.aade.mydata.model.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One VAT information row ({@code InvoiceVatDetailType}).
 *
 * <p>{@code Vat301} … {@code VatUnclassified381} are the AADE VAT code cells,
 * in schema order. Component names keep the XSD capitalisation.</p>
 *
 * @param Mark          the invoice mark
 * @param IsCancelled   whether the invoice is cancelled
 * @param IssueDate     the invoice issue date and time
 */
public record InvoiceVatDetail(
        String Mark,
        Boolean IsCancelled,
        LocalDateTime IssueDate,
        BigDecimal Vat301,
        BigDecimal Vat302,
        BigDecimal Vat303,
        BigDecimal Vat304,
        BigDecimal Vat305,
        BigDecimal Vat306,
        BigDecimal Vat331,
        BigDecimal Vat332,
        BigDecimal Vat333,
        BigDecimal Vat334,
        BigDecimal Vat335,
        BigDecimal Vat336,
        BigDecimal Vat361,
        BigDecimal Vat362,
        BigDecimal Vat363,
        BigDecimal Vat364,
        BigDecimal Vat365,
        BigDecimal Vat366,
        BigDecimal Vat381,
        BigDecimal Vat382,
        BigDecimal Vat383,
        BigDecimal Vat384,
        BigDecimal Vat385,
        BigDecimal Vat386,
        BigDecimal Vat342,
        BigDecimal Vat345,
        BigDecimal Vat348,
        BigDecimal Vat349,
        BigDecimal Vat310,
        BigDecimal Vat402,
        BigDecimal Vat407,
        BigDecimal Vat411,
        BigDecimal Vat423,
        BigDecimal Vat422,
        BigDecimal VatUnclassified361,
        BigDecimal VatUnclassified381) {
}
