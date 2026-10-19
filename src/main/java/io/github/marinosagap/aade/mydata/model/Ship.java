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
}
