package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA correlated entity types ({@code EntityType}, codes 1–6).
 */
public enum EntityType {

    /** Φορολογικός Εκπρόσωπος. */ TAX_REPRESENTATIVE(1),
    /** Διαμεσολαβητής. */ INTERMEDIARY(2),
    /** Μεταφορέας. */ TRANSPORTER(3),
    /** Λήπτης του Αποστολέα (Πωλητή). */ RECEIVER_OF_SENDER(4),
    /** Αποστολέας (Πωλητής). */ SENDER(5),
    /** Λοιπές Συσχετιζόμενες Οντότητες. */ OTHER_CORRELATED_ENTITIES(6);

    private final int code;

    EntityType(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE correlated entity type code.
     *
     * @return the wire value (1–6)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a correlated entity type by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static EntityType fromCode(int code) {
        for (EntityType value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown entity type code: " + code);
    }
}
