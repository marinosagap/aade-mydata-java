package io.github.marinosagap.aade.mydata.model;

import java.time.LocalDate;

/**
 * One invoice cancellation ({@code CancelledInvoiceType}).
 *
 * @param invoiceMark      the mark of the invoice being cancelled
 * @param cancellationMark the existing cancellation mark, when amending
 * @param cancellationDate the cancellation date
 */
public record CancelledInvoice(Long invoiceMark, Long cancellationMark, LocalDate cancellationDate) {
}
