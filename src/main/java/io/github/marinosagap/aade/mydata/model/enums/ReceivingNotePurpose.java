package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA receiving note purposes ({@code receivingNotePurpose}, codes 1–7).
 */
public enum ReceivingNotePurpose {

    /** Μη Υπόχρεος Έκδοσης. */ NOT_OBLIGED_TO_ISSUE(1),
    /** Άρνηση Έκδοσης / Εκ Παραδρομής Μη Έκδοση. */ REFUSAL_OR_INADVERTENT_NON_ISSUANCE(2),
    /** Ενδοκοινοτική Απόκτηση. */ INTRA_COMMUNITY_ACQUISITION(3),
    /** Απόκτηση Τρίτη Χώρα. */ THIRD_COUNTRY_ACQUISITION(4),
    /** Ποσοτικός Έλεγχος (μόνο τύπος 10.1). */ QUANTITATIVE_CONTROL(5),
    /** Μη / Μερική Παράδοση. */ NON_OR_PARTIAL_DELIVERY(6),
    /** Λοιπές Περιπτώσεις. */ OTHER_CASES(7);

    private final int code;

    ReceivingNotePurpose(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE receiving note purpose code.
     *
     * @return the wire value (1–7)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a receiving note purpose by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static ReceivingNotePurpose fromCode(int code) {
        for (ReceivingNotePurpose value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown receiving note purpose code: " + code);
    }
}
