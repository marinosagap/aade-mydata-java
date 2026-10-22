package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.CountryCode;

/**
 * The party receiving an invoice ({@code counterpart} in the AADE XML schema).
 *
 * @param vatNumber         nine-digit VAT number
 * @param country           country of the VAT number
 * @param branch            branch number, or {@code null} when omitted
 * @param name              party name
 * @param address           postal address
 * @param documentIdNo      document identity number
 * @param supplyAccountNo   supply account number
 * @param countryDocumentId issuing country of the document identity number
 */
public record Counterpart(
        String vatNumber,
        CountryCode country,
        Integer branch,
        String name,
        Address address,
        String documentIdNo,
        String supplyAccountNo,
        CountryCode countryDocumentId) implements Party {

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link Counterpart}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it.</p>
     */
    public static final class Builder {

        private String vatNumber;
        private CountryCode country;
        private Integer branch;
        private String name;
        private Address address;
        private String documentIdNo;
        private String supplyAccountNo;
        private CountryCode countryDocumentId;

        private Builder() {
        }

        public Builder vatNumber(String vatNumber) {
            this.vatNumber = vatNumber;
            return this;
        }

        public Builder country(CountryCode country) {
            this.country = country;
            return this;
        }

        public Builder branch(Integer branch) {
            this.branch = branch;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder address(Address address) {
            this.address = address;
            return this;
        }

        public Builder documentIdNo(String documentIdNo) {
            this.documentIdNo = documentIdNo;
            return this;
        }

        public Builder supplyAccountNo(String supplyAccountNo) {
            this.supplyAccountNo = supplyAccountNo;
            return this;
        }

        public Builder countryDocumentId(CountryCode countryDocumentId) {
            this.countryDocumentId = countryDocumentId;
            return this;
        }

        /**
         * Builds an immutable {@link Counterpart}.
         *
         * @return the counterpart
         */
        public Counterpart build() {
            return new Counterpart(vatNumber, country, branch, name, address,
                    documentIdNo, supplyAccountNo, countryDocumentId);
        }
    }
}
