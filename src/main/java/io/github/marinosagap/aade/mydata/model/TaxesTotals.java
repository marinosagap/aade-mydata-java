package io.github.marinosagap.aade.mydata.model;

import java.util.List;

/**
 * Container for invoice tax totals ({@code taxesTotals} in the AADE schema).
 *
 * @param taxes the tax rows, or {@code null} when the element is omitted
 */
public record TaxesTotals(List<TaxTotals> taxes) {

    public TaxesTotals {
        taxes = taxes == null ? null : List.copyOf(taxes);
    }
}
