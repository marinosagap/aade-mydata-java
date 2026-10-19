package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA stamp duty categories ({@code StampCategory}, codes 1–4).
 */
public enum StampDutyPercentCategory {

    /** Συντελεστής 1,2 %. */ ONE_POINT_TWO_PERCENT(1),
    /** Συντελεστής 2,4 %. */ TWO_POINT_FOUR_PERCENT(2),
    /** Συντελεστής 3,6 %. */ THREE_POINT_SIX_PERCENT(3),
    /** Λοιπές περιπτώσεις Ψηφιακού Τέλους Συναλλαγής. */ OTHER_DIGITAL_TRANSACTION_FEE_CASES(4);

    private final int code;

    StampDutyPercentCategory(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE stamp duty code.
     *
     * @return the wire value (1–4)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a stamp duty category by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static StampDutyPercentCategory fromCode(int code) {
        for (StampDutyPercentCategory value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown stamp duty category code: " + code);
    }
}
