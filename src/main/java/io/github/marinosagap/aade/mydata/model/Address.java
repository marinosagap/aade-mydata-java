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
}
