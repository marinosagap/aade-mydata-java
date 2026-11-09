/**
 * Documents returned by the myDATA query endpoints.
 *
 * <p>The {@code Request*} endpoints of
 * {@link io.github.marinosagap.aade.mydata.http.MydataClient} return their
 * results as the records in this package:</p>
 *
 * <ul>
 *   <li>{@link io.github.marinosagap.aade.mydata.model.request.RequestedDoc}
 *       &mdash; invoices, cancellations, classifications and payment methods
 *       from {@code requestDocs} and {@code requestTransmittedDocs}.</li>
 *   <li>{@link io.github.marinosagap.aade.mydata.model.request.RequestedVatInfo}
 *       and {@link io.github.marinosagap.aade.mydata.model.request.RequestedE3Info}
 *       &mdash; VAT and E3 rows.</li>
 *   <li>{@link io.github.marinosagap.aade.mydata.model.request.RequestedBookInfo}
 *       &mdash; income and expense summary rows from {@code requestMyIncome}
 *       and {@code requestMyExpenses}.</li>
 * </ul>
 *
 * <p>Large result sets are paged. Every document carries a
 * {@link io.github.marinosagap.aade.mydata.model.request.ContinuationToken};
 * pass it to the next call to fetch the following page. It is {@code null} on
 * the last page.</p>
 *
 * <p>These records are decoded from AADE responses, not built by callers. As in
 * the rest of the model, component names keep the exact AADE or XSD
 * capitalisation (for example {@code Vat301} or {@code V_Afm}).</p>
 */
package io.github.marinosagap.aade.mydata.model.request;
