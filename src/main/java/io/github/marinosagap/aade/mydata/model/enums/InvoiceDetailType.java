package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA invoice detail marking ({@code invoiceDetailType}, codes 1–2).
 */
public enum InvoiceDetailType {

    /** Εκκαθάριση Πωλήσεων Τρίτων. */ THIRD_PARTY_SALES_SETTLEMENT(1),
    /** Αμοιβή από Πωλήσεις Τρίτων. */ THIRD_PARTY_SALES_FEE(2);

    private final int code;

    InvoiceDetailType(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE invoice detail type code.
     *
     * @return the wire value (1–2)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up an invoice detail type by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static InvoiceDetailType fromCode(int code) {
        for (InvoiceDetailType value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown invoice detail type code: " + code);
    }
}
