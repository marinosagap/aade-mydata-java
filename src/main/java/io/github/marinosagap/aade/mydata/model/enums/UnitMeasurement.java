package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA measurement units ({@code QuantityType}, codes 1–7).
 */
public enum UnitMeasurement {

    /** Τεμάχια. */ PIECES(1),
    /** Κιλά. */ KILOGRAMS(2),
    /** Λίτρα. */ LITRES(3),
    /** Μέτρα. */ METRES(4),
    /** Τετραγωνικά Μέτρα. */ SQUARE_METRES(5),
    /** Κυβικά Μέτρα. */ CUBIC_METRES(6),
    /** Τεμάχια - Λοιπές Περιπτώσεις. */ PIECES_OTHER_CASES(7);

    private final int code;

    UnitMeasurement(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE measurement unit code.
     *
     * @return the wire value (1–7)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a measurement unit by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static UnitMeasurement fromCode(int code) {
        for (UnitMeasurement value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown measurement unit code: " + code);
    }
}
