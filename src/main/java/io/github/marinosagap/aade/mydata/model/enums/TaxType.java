package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA tax type discriminators ({@code taxType}, codes 1–5).
 *
 * <p>The type selects which category table applies to a tax totals row:
 * withheld tax, fees, other taxes, digital transaction fee or deductions.</p>
 */
public enum TaxType {

    /** Παρακρατούμενος Φόρος. */ WITHHELD_TAX(1),
    /** Τέλη. */ FEE(2),
    /** Λοιποί Φόροι. */ OTHER_TAX(3),
    /** Ψηφιακό Τέλος Συναλλαγής. */ DIGITAL_TRANSACTION_FEE(4),
    /** Κρατήσεις. */ DEDUCTIONS(5);

    private final int code;

    TaxType(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE tax type code.
     *
     * @return the wire value (1–5)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a tax type by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static TaxType fromCode(int code) {
        for (TaxType value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown tax type code: " + code);
    }
}
