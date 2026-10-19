package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA movement purposes ({@code movePurpose} / {@code movePurposeLine}, codes 1–20).
 */
public enum MovePurpose {

    /** Πώληση. */ SALE(1),
    /** Πώληση για Λογαριασμό Τρίτων. */ SALE_ON_BEHALF_OF_THIRD_PARTY(2),
    /** Δειγματισμός. */ SAMPLE(3),
    /** Έκθεση. */ EXHIBITION(4),
    /** Επιστροφή. */ RETURN(5),
    /** Φύλαξη. */ SAFEKEEPING(6),
    /** Επεξεργασία - Συναρμολόγηση - Αποσυναρμολόγηση. */ PROCESSING_ASSEMBLY_DISASSEMBLY(7),
    /** Ενδοδιακίνηση. */ INTERNAL_MOVEMENT(8),
    /** Αγορά. */ PURCHASE(9),
    /** Εφοδιασμός πλοίων και αεροσκαφών. */ SHIP_AIRCRAFT_SUPPLY(10),
    /** Δωρεάν διάθεση. */ FREE_DISTRIBUTION(11),
    /** Εγγύηση. */ WARRANTY(12),
    /** Χρησιδανεισμός. */ LOAN_FOR_USE(13),
    /** Αποθήκευση σε Τρίτους. */ STORAGE_AT_THIRD_PARTY(14),
    /** Επιστροφή από Φύλαξη. */ RETURN_FROM_SAFEKEEPING(15),
    /** Ανακύκλωση. */ RECYCLING(16),
    /** Καταστροφή άχρηστου υλικού. */ DESTRUCTION_OF_USELESS_MATERIAL(17),
    /** Διακίνηση Παγίων (Ενδοδιακίνηση). */ FIXED_ASSETS_MOVEMENT(18),
    /** Λοιπές Διακινήσεις. */ OTHER_MOVEMENTS(19),
    /** Μεταφορές - Ταχυμεταφορές. */ TRANSPORT_COURIER(20);

    private final int code;

    MovePurpose(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE movement purpose code.
     *
     * @return the wire value (1–20)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a movement purpose by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static MovePurpose fromCode(int code) {
        for (MovePurpose value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown movement purpose code: " + code);
    }
}
