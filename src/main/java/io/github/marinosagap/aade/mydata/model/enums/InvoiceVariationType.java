package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA invoice variation (deviation) types ({@code invoiceVariationType}, codes 1–4).
 */
public enum InvoiceVariationType {

    /** Διαβίβαση Παράλειψης από Λήπτη. */ TRANSMISSION_OMISSION_BY_RECEIVER(1),
    /** Διαβίβαση Παράλειψης από Εκδότη. */ TRANSMISSION_OMISSION_BY_ISSUER(2),
    /** Διαβίβαση Απόκλισης από Λήπτη. */ TRANSMISSION_DEVIATION_BY_RECEIVER(3),
    /** Διαβίβαση Απόκλισης από Εκδότη. */ TRANSMISSION_DEVIATION_BY_ISSUER(4);

    private final int code;

    InvoiceVariationType(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE invoice variation code.
     *
     * @return the wire value (1–4)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up an invoice variation type by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static InvoiceVariationType fromCode(int code) {
        for (InvoiceVariationType value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown invoice variation type code: " + code);
    }
}
