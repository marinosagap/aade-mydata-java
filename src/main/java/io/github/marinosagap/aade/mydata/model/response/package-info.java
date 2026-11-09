/**
 * Responses returned by the myDATA submission endpoints.
 *
 * <p>Every submission method of
 * {@link io.github.marinosagap.aade.mydata.http.MydataClient} returns a
 * {@link io.github.marinosagap.aade.mydata.model.response.ResponseDoc}. It holds
 * one {@link io.github.marinosagap.aade.mydata.model.response.AadeResponse} per
 * submitted entity, in submission order, carrying the identifiers AADE assigned
 * (invoice UID and mark, classification mark, cancellation mark,
 * authentication code) or, when AADE rejected the entity, a
 * {@link io.github.marinosagap.aade.mydata.model.response.ResponseErrors}
 * container.</p>
 *
 * <p>A {@code ResponseDoc} is a business document: a 2xx reply that contains
 * per-item errors is still a successful call, so check each item's
 * {@link io.github.marinosagap.aade.mydata.model.response.ResponseStatusCode}
 * rather than assuming the whole batch was accepted.</p>
 */
package io.github.marinosagap.aade.mydata.model.response;
