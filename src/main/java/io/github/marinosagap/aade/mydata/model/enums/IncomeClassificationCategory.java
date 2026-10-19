package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA income classification categories ({@code IncomeClassificationCategoryType}).
 *
 * <p>Codes are the exact AADE string values. Type constants are named after their code;
 * category constants use the readable {@code CATEGORY_x} form.</p>
 */
public enum IncomeClassificationCategory {

    /** Έσοδα από Πώληση Εμπορευμάτων */ CATEGORY_1_1("category1_1"),
    /** Έσοδα από Πώληση Προϊόντων */ CATEGORY_1_2("category1_2"),
    /** Έσοδα από Παροχή Υπηρεσιών */ CATEGORY_1_3("category1_3"),
    /** Έσοδα από Πώληση Παγίων */ CATEGORY_1_4("category1_4"),
    /** Λοιπά Έσοδα / Κέρδη */ CATEGORY_1_5("category1_5"),
    /** Αυτοπαραδόσεις / Ιδιοχρησιμοποιήσεις */ CATEGORY_1_6("category1_6"),
    /** Έσοδα για λογαριασμό τρίτων */ CATEGORY_1_7("category1_7"),
    /** Έσοδα προηγούμενων χρήσεων */ CATEGORY_1_8("category1_8"),
    /** Έσοδα επομένων χρήσεων */ CATEGORY_1_9("category1_9"),
    /** Λοιπές Εγγραφές Τακτοποίησης Εσόδων */ CATEGORY_1_10("category1_10"),
    /** Λοιπά Πληροφοριακά Στοιχεία Εσόδων */ CATEGORY_1_95("category1_95"),
    /** Διακίνηση */ CATEGORY_3("category3");

    private final String code;

    IncomeClassificationCategory(String code) {
        this.code = code;
    }

    /**
     * Returns the exact AADE classification code.
     *
     * @return the wire value, e.g. {@code category1_1}
     */
    public String code() {
        return code;
    }

    /**
     * Looks up a classification by its exact AADE code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static IncomeClassificationCategory fromCode(String code) {
        for (IncomeClassificationCategory value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown classification code: " + code);
    }
}
