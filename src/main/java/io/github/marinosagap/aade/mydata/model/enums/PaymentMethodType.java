package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA payment method codes ({@code PaymentMethod} in the XSD).
 *
 * <p>{@link #code()} returns the numeric AADE code.</p>
 */
public enum PaymentMethodType {

    /** Εγχώριος τραπεζικός λογαριασμός. */
    DOMESTIC_BANK_ACCOUNT(1),
    /** Αλλοδαπός τραπεζικός λογαριασμός. */
    FOREIGN_BANK_ACCOUNT(2),
    /** Μετρητά. */
    CASH(3),
    /** Επιταγή. */
    CHEQUE(4),
    /** Επί πιστώσει. */
    ON_CREDIT(5),
    /** Web banking. */
    WEB_BANKING(6),
    /** POS / ePOS. */
    POS(7),
    /** IRIS. */
    IRIS(8);

    private final int code;

    PaymentMethodType(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE payment method code.
     *
     * @return the wire value (1–8)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a payment method by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static PaymentMethodType fromCode(int code) {
        for (PaymentMethodType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown payment method code: " + code);
    }
}
