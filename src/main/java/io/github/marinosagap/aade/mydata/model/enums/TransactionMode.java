package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA recipient transaction modes ({@code transactionMode}, codes 1–2).
 *
 * <p>The XSD defines only codes 1 and 2. Code 0 (“accept”) is not a valid
 * transaction mode and is deliberately absent.</p>
 */
public enum TransactionMode {

    /** Απόρριψη του παραστατικού λόγω διαφωνίας. */ REJECTION_DISAGREEMENT(1),
    /** Απόρριψη του παραστατικού λόγω απόκλισης στα ποσά. */ REJECTION_AMOUNT_DEVIATION(2);

    private final int code;

    TransactionMode(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE transaction mode code.
     *
     * @return the wire value (1–2)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a transaction mode by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown, including 0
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
