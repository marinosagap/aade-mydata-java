package io.github.marinosagap.aade.mydata.model;

import java.util.List;

/**
 * Cancellation submission wrapper ({@code cancelledInvoicesDoc}).
 *
 * @param cancelledInvoice the cancellations, or {@code null} when omitted
 */
public record CancelledInvoicesDoc(List<CancelledInvoice> cancelledInvoice) {

    public CancelledInvoicesDoc {
        cancelledInvoice = cancelledInvoice == null ? null : List.copyOf(cancelledInvoice);
    }
}
