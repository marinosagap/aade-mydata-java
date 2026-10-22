package io.github.marinosagap.aade.mydata.model;

/**
 * A postal address ({@code AddressType} in the AADE XML schema).
 *
 * @param street     street name
 * @param number     street number
 * @param postalCode postal code
 * @param city       city
 */
public record Address(String street, String number, String postalCode, String city) {

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link Address}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it.</p>
     */
    public static final class Builder {

        private String street;
        private String number;
        private String postalCode;
        private String city;

        private Builder() {
        }

        public Builder street(String street) {
            this.street = street;
            return this;
        }

        public Builder number(String number) {
            this.number = number;
            return this;
        }

        public Builder postalCode(String postalCode) {
            this.postalCode = postalCode;
            return this;
        }

        public Builder city(String city) {
            this.city = city;
            return this;
        }

        /**
         * Builds an immutable {@link Address}.
         *
         * @return the address
         */
        public Address build() {
            return new Address(street, number, postalCode, city);
        }
    }
}
