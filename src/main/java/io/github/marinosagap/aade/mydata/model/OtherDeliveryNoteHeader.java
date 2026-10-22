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

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link OtherDeliveryNoteHeader}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it.</p>
     */
    public static final class Builder {

        private Address loadingAddress;
        private Address deliveryAddress;
        private Integer startShippingBranch;
        private Integer completeShippingBranch;

        private Builder() {
        }

        public Builder loadingAddress(Address loadingAddress) {
            this.loadingAddress = loadingAddress;
            return this;
        }

        public Builder deliveryAddress(Address deliveryAddress) {
            this.deliveryAddress = deliveryAddress;
            return this;
        }

        public Builder startShippingBranch(Integer startShippingBranch) {
            this.startShippingBranch = startShippingBranch;
            return this;
        }

        public Builder completeShippingBranch(Integer completeShippingBranch) {
            this.completeShippingBranch = completeShippingBranch;
            return this;
        }

        /**
         * Builds an immutable {@link OtherDeliveryNoteHeader}.
         *
         * @return the delivery-note header
         */
        public OtherDeliveryNoteHeader build() {
            return new OtherDeliveryNoteHeader(loadingAddress, deliveryAddress,
                    startShippingBranch, completeShippingBranch);
        }
    }
}
