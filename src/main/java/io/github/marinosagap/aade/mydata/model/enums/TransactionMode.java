package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA recipient transaction modes ({@code transactionMode}, codes 0–2).
 *
 * <p>The XSD restricts the value to 1 and 2, but AADE emits code 0 in the
 * expenses classifications of real book responses, so {@link #ACCEPTANCE} is
 * part of the enum. It exists for decoding only: a document that carries it is
 * rejected by {@link io.github.marinosagap.aade.mydata.xml.MydataXml#validate},
 * because the schema does not allow 0.</p>
 */
public enum TransactionMode {

    /** Απόρριψη του παραστατικού λόγω διαφωνίας. */ REJECTION_DISAGREEMENT(1),
    /** Απόρριψη του παραστατικού λόγω απόκλισης στα ποσά. */ REJECTION_AMOUNT_DEVIATION(2),
    /**
     * Αποδοχή, χωρίς απόρριψη ({@code 0}).
     *
     * <p>Not part of the schema. AADE writes it in book responses, so it must
     * decode; it must never be submitted.</p>
     */
    ACCEPTANCE(0);

    private final int code;

    TransactionMode(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE transaction mode code.
     *
     * @return the wire value (0–2)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a transaction mode by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static TransactionMode fromCode(int code) {
        for (TransactionMode value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown transaction mode code: " + code);
    }
}
