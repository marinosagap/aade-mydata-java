package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.CountryCode;

/**
 * Common contract for the two parties of an invoice: the issuer and the
 * counterpart.
 *
 * <p>The AADE schema models both with the same {@code PartyType}, but keeping
 * them as distinct types prevents an issuer being passed where a counterpart
 * is expected and vice versa.</p>
 */
public sealed interface Party permits Issuer, Counterpart {

    /**
     * Returns the nine-digit VAT number.
     *
     * @return the VAT number
     */
    String vatNumber();

    /**
     * Returns the country of the VAT number.
     *
     * @return the country
     */
    CountryCode country();

    /**
     * Returns the branch number.
     *
     * @return the branch number, or {@code null} when omitted
     */
    Integer branch();

    /**
     * Returns the party's name.
     *
     * @return the name
     */
    String name();

    /**
     * Returns the postal address.
     *
     * @return the address
     */
    Address address();

    /**
     * Returns the document identity number.
     *
     * @return the document identity number
     */
    String documentIdNo();

    /**
     * Returns the supply account number.
     *
     * @return the supply account number
     */
    String supplyAccountNo();

    /**
     * Returns the issuing country of the document identity number.
     *
     * @return the issuing country
     */
    CountryCode countryDocumentId();
}
