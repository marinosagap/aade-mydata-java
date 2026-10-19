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
}
