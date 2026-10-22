package io.github.marinosagap.aade.mydata.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link InvoicesDoc}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it. A list that is never set remains {@code null}.</p>
     */
    public static final class Builder {

        private List<AadeBookInvoice> invoice;

        private Builder() {
        }

        public Builder addInvoice(AadeBookInvoice value) {
            Objects.requireNonNull(value, "value");
            if (invoice == null) {
                invoice = new ArrayList<>();
            }
            invoice.add(value);
            return this;
        }

        public Builder invoice(List<AadeBookInvoice> values) {
            this.invoice = new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        /**
         * Builds an immutable {@link InvoicesDoc}.
         *
         * @return the invoice document
         */
        public InvoicesDoc build() {
            return new InvoicesDoc(invoice);
        }
    }
}
