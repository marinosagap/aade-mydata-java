package io.github.marinosagap.aade.mydata.model;

import java.util.List;

/**
 * The root document sent to and received from AADE myDATA
 * ({@code InvoicesDoc} in the XML schema).
 *
 * <p>The component is singular ({@code invoice}) because it is the name of the
 * repeated XML element.</p>
 *
 * @param invoice the invoices in this document
 */
public record InvoicesDoc(List<AadeBookInvoice> invoice) {

    public InvoicesDoc {
        invoice = invoice == null ? null : List.copyOf(invoice);
    }
}
