package io.github.marinosagap.aade.mydata.model;

/**
 * Delivery-note addresses and branch identifiers ({@code otherDeliveryNoteHeader}).
 *
 * @param loadingAddress         address where goods are loaded
 * @param deliveryAddress        address where goods are delivered
 * @param startShippingBranch    branch that starts the shipment
 * @param completeShippingBranch branch that completes the shipment
 */
public record OtherDeliveryNoteHeader(
        Address loadingAddress,
        Address deliveryAddress,
        Integer startShippingBranch,
        Integer completeShippingBranch) {
}
