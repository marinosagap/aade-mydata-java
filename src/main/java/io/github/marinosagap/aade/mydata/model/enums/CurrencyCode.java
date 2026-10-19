package io.github.marinosagap.aade.mydata.model.enums;

/**
 * Currency codes accepted by the AADE myDATA API.
 *
 * <p>The set follows ISO 4217 and also contains legacy codes that AADE still
 * accepts (for example {@code BYR}, {@code EEK} and {@code ZMK}). Each
 * constant's name is its code, and {@link #code()} returns it.</p>
 */
public enum CurrencyCode {

    AED, AFN, ALL, AMD, ANG, AOA, ARS, AUD, AWG, AZN,
    BAM, BBD, BDT, BGN, BHD, BIF, BMD, BND, BOB, BOV, BRL, BSD, BTN, BWP, BYR, BZD,
    CAD, CDF, CHF, CLF, CLP, CNY, COP, COU, CRC, CUC, CUP, CVE, CZK,
    DJF, DKK, DOP, DZD,
    EEK, EGP, ERN, ETB, EUR,
    FJD, FKP,
    GBP, GEL, GHS, GIP, GMD, GNF, GTQ, GWP, GYD,
    HKD, HNL, HRK, HTG, HUF,
    IDR, ILS, INR, IQD, IRR, ISK,
    JMD, JOD, JPY,
    KES, KGS, KHR, KMF, KPW, KRW, KWD, KYD, KZT,
    LAK, LBP, LKR, LRD, LSL, LTL, LVL, LYD,
    MAD, MDL, MGA, MKD, MMK, MNT, MOP, MRO, MUR, MVR, MWK, MXN, MXV, MYR, MZN,
    NAD, NGN, NIO, NOK, NPR, NZD,
    OMR,
    PAB, PEN, PGK, PHP, PKR, PLN, PYG,
    QAR,
    RON, RSD, RUB, RWF,
    SAR, SBD, SCR, SDG, SEK, SGD, SHP, SLL, SOS, SRD, STD, SVC, SYP, SZL,
    THB, TJS, TMT, TND, TOP, TRY, TTD, TVD, TWD, TZS,
    UAH, UGX, USD, UYU, UZS,
    VEF, VND, VUV,
    WST,
    XAF, XCD, XOF, XPD, XPF,
    YER,
    ZAR, ZMK, ZWL;

    /**
     * Returns the three-letter ISO code for this constant.
     *
     * @return the AADE wire value, never {@code null}
     */
    public String code() {
        return name();
    }

    /**
     * Looks up a currency code.
     *
     * @param code the three-letter ISO code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown or {@code null}
     */
    public static CurrencyCode fromCode(String code) {
        try {
            return CurrencyCode.valueOf(code);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Unknown currency code: " + code, e);
        }
    }
}
