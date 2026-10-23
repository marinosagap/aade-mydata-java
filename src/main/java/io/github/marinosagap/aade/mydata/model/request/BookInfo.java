package io.github.marinosagap.aade.mydata.model.request;

import java.math.BigDecimal;

/**
 * One income or expense summary row from {@code RequestMyIncome} or
 * {@code RequestMyExpenses} ({@code BookInfo} in the AADE response).
 *
 * <p>Each row aggregates the documents for one counterparty, issue date and
 * invoice type. The amounts are already totals, so {@code vatAmount} is the
 * VAT of every document the row stands for.</p>
 *
 * <p>The codes, date text and marks are kept as AADE sends them. These
 * endpoints do not publish an XSD, and the values are not needed to compute
 * the totals.</p>
 *
 * @param counterVatNumber  the counterparty VAT number, or {@code null}
 * @param issueDate         the issue date text, or {@code null}
 * @param invType           the invoice type code, or {@code null}
 * @param selfPricing       whether the row contains self-priced documents, or
 *                          {@code null}
 * @param invoiceDetailType the document detail/characterisation code, or
 *                          {@code null}
 * @param netValue          the net value, or {@code null}
 * @param vatAmount         the VAT amount, or {@code null}
 * @param withheldAmount    the withheld tax, or {@code null}
 * @param otherTaxesAmount  the other taxes, or {@code null}
 * @param stampDutyAmount   the digital transaction stamp duty, or {@code null}
 * @param feesAmount        the fees, or {@code null}
 * @param deductionsAmount  the deductions, or {@code null}
 * @param thirdPartyAmount  the third-party amount, or {@code null}
 * @param grossValue        the gross value, or {@code null}
 * @param count             the number of aggregated documents, or {@code null}
 * @param minMark           the lowest mark in the row, or {@code null}
 * @param maxMark           the highest mark in the row, or {@code null}
 */
public record BookInfo(
        String counterVatNumber,
        String issueDate,
        String invType,
        Boolean selfPricing,
        String invoiceDetailType,
        BigDecimal netValue,
        BigDecimal vatAmount,
        BigDecimal withheldAmount,
        BigDecimal otherTaxesAmount,
        BigDecimal stampDutyAmount,
        BigDecimal feesAmount,
        BigDecimal deductionsAmount,
        BigDecimal thirdPartyAmount,
        BigDecimal grossValue,
        Integer count,
        String minMark,
        String maxMark) {
}
