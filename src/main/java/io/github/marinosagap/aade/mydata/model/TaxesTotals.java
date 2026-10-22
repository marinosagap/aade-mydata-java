package io.github.marinosagap.aade.mydata.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Container for invoice tax totals ({@code taxesTotals} in the AADE schema).
 *
 * @param taxes the tax rows, or {@code null} when the element is omitted
 */
public record TaxesTotals(List<TaxTotals> taxes) {

    public TaxesTotals {
        taxes = taxes == null ? null : List.copyOf(taxes);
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
     * Mutable builder for {@link TaxesTotals}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it. A list that is never set remains {@code null}.</p>
     */
    public static final class Builder {

        private List<TaxTotals> taxes;

        private Builder() {
        }

        public Builder addTax(TaxTotals value) {
            Objects.requireNonNull(value, "value");
            if (taxes == null) {
                taxes = new ArrayList<>();
            }
            taxes.add(value);
            return this;
        }

        public Builder taxes(List<TaxTotals> values) {
            this.taxes = new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        /**
         * Builds an immutable {@link TaxesTotals}.
         *
         * @return the tax totals
         */
        public TaxesTotals build() {
            return new TaxesTotals(taxes);
        }
    }
}
