package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA reverse delivery note purposes ({@code reverseDeliveryNotePurpose}, codes 1–5).
 */
public enum ReverseDeliveryNotePurpose {

    /** Μη Υπόχρεος Έκδοσης. */ NOT_OBLIGED_TO_ISSUE(1),
    /** Άρνηση Έκδοσης / Εκ Παραδρομής Μη Έκδοση. */ REFUSAL_OR_INADVERTENT_NON_ISSUANCE(2),
    /** Ενδοκοινοτική Απόκτηση. */ INTRA_COMMUNITY_ACQUISITION(3),
    /** Απόκτηση Τρίτη Χώρα. */ THIRD_COUNTRY_ACQUISITION(4),
    /** Αντίστροφη Υποχρέωση. */ REVERSE_CHARGE(5);

    private final int code;

    ReverseDeliveryNotePurpose(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE reverse delivery note purpose code.
     *
     * @return the wire value (1–5)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a reverse delivery note purpose by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static ReverseDeliveryNotePurpose fromCode(int code) {
        for (ReverseDeliveryNotePurpose value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown reverse delivery note purpose code: " + code);
    }
}
