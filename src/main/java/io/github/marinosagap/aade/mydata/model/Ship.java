package io.github.marinosagap.aade.mydata.model;

import java.time.LocalDate;

/**
 * Ship identity for a customs document ({@code ShipType} in the AADE schema).
 *
 * @param applicationId   customs application identifier
 * @param applicationDate customs application date
 * @param doy             customs office (ΔΟΥ)
 * @param shipId          ship identifier
 */
public record Ship(String applicationId, LocalDate applicationDate, String doy, String shipId) {

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link Ship}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it.</p>
     */
    public static final class Builder {

        private String applicationId;
        private LocalDate applicationDate;
        private String doy;
        private String shipId;

        private Builder() {
        }

        public Builder applicationId(String applicationId) {
            this.applicationId = applicationId;
            return this;
        }

        public Builder applicationDate(LocalDate applicationDate) {
            this.applicationDate = applicationDate;
            return this;
        }

        public Builder doy(String doy) {
            this.doy = doy;
            return this;
        }

        public Builder shipId(String shipId) {
            this.shipId = shipId;
            return this;
        }

        /**
         * Builds an immutable {@link Ship}.
         *
         * @return the ship
         */
        public Ship build() {
            return new Ship(applicationId, applicationDate, doy, shipId);
        }
    }
}
